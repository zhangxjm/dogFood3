const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { auth } = require('../middleware/auth');

const router = express.Router();

router.post('/register', [
  body('username').isLength({ min: 3, max: 20 }).withMessage('用户名长度需在3-20个字符之间'),
  body('password').isLength({ min: 6 }).withMessage('密码至少6个字符'),
  body('email').isEmail().withMessage('请输入有效的邮箱地址'),
  body('phone').optional().isMobilePhone('zh-CN').withMessage('请输入有效的手机号')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { username, password, email, phone, realName, studentId } = req.body;

    const [existingUsers] = await pool.execute(
      'SELECT id FROM users WHERE username = ? OR email = ?',
      [username, email]
    );

    if (existingUsers.length > 0) {
      return res.status(400).json({ message: '用户名或邮箱已存在' });
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const [result] = await pool.execute(
      'INSERT INTO users (username, password, email, phone, real_name, student_id, role, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)',
      [username, hashedPassword, email, phone || null, realName || null, studentId || null, 'user', 'active']
    );

    const token = jwt.sign(
      { userId: result.insertId, username, role: 'user' },
      process.env.JWT_SECRET,
      { expiresIn: process.env.JWT_EXPIRES_IN }
    );

    res.status(201).json({
      message: '注册成功',
      token,
      user: {
        id: result.insertId,
        username,
        email,
        role: 'user'
      }
    });
  } catch (error) {
    next(error);
  }
});

router.post('/login', [
  body('username').notEmpty().withMessage('请输入用户名'),
  body('password').notEmpty().withMessage('请输入密码')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { username, password } = req.body;

    const [users] = await pool.execute(
      'SELECT * FROM users WHERE username = ? OR email = ?',
      [username, username]
    );

    if (users.length === 0) {
      return res.status(401).json({ message: '用户名或密码错误' });
    }

    const user = users[0];
    const isMatch = await bcrypt.compare(password, user.password);

    if (!isMatch) {
      return res.status(401).json({ message: '用户名或密码错误' });
    }

    if (user.status !== 'active') {
      return res.status(403).json({ message: '账户已被禁用，请联系管理员' });
    }

    const token = jwt.sign(
      { userId: user.id, username: user.username, role: user.role },
      process.env.JWT_SECRET,
      { expiresIn: process.env.JWT_EXPIRES_IN }
    );

    res.json({
      message: '登录成功',
      token,
      user: {
        id: user.id,
        username: user.username,
        email: user.email,
        role: user.role,
        realName: user.real_name,
        studentId: user.student_id,
        phone: user.phone
      }
    });
  } catch (error) {
    next(error);
  }
});

router.get('/profile', auth, async (req, res, next) => {
  try {
    const [users] = await pool.execute(
      'SELECT id, username, email, phone, real_name, student_id, role, status, created_at FROM users WHERE id = ?',
      [req.user.id]
    );

    if (users.length === 0) {
      return res.status(404).json({ message: '用户不存在' });
    }

    res.json(users[0]);
  } catch (error) {
    next(error);
  }
});

router.put('/profile', auth, [
  body('email').optional().isEmail().withMessage('请输入有效的邮箱地址'),
  body('phone').optional().isMobilePhone('zh-CN').withMessage('请输入有效的手机号')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { email, phone, realName, studentId } = req.body;

    const [existingUsers] = await pool.execute(
      'SELECT id FROM users WHERE (email = ?) AND id != ?',
      [email, req.user.id]
    );

    if (existingUsers.length > 0) {
      return res.status(400).json({ message: '邮箱已被使用' });
    }

    await pool.execute(
      'UPDATE users SET email = ?, phone = ?, real_name = ?, student_id = ? WHERE id = ?',
      [email || req.user.email, phone || null, realName || null, studentId || null, req.user.id]
    );

    res.json({ message: '资料更新成功' });
  } catch (error) {
    next(error);
  }
});

module.exports = router;
