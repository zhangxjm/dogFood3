const express = require('express');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const router = express.Router();

router.get('/', authenticateToken, async (req, res) => {
  try {
    const [rows] = await pool.execute('SELECT * FROM teachers ORDER BY created_at DESC');
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取教师列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;
    const [rows] = await pool.execute('SELECT * FROM teachers WHERE id = ?', [id]);
    
    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: '教师不存在'
      });
    }

    res.json({
      success: true,
      data: rows[0]
    });
  } catch (error) {
    console.error('获取教师详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.post('/', authenticateToken, [
  body('name').notEmpty().withMessage('教师姓名不能为空'),
  body('gender').notEmpty().withMessage('性别不能为空'),
  body('phone').notEmpty().withMessage('联系电话不能为空')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    const { name, gender, phone, email, specialty, avatar, bio } = req.body;

    const [result] = await pool.execute(
      'INSERT INTO teachers (name, gender, phone, email, specialty, avatar, bio) VALUES (?, ?, ?, ?, ?, ?, ?)',
      [name, gender, phone, email, specialty, avatar, bio]
    );

    res.status(201).json({
      success: true,
      message: '教师创建成功',
      data: { id: result.insertId }
    });
  } catch (error) {
    console.error('创建教师错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id', authenticateToken, [
  body('name').notEmpty().withMessage('教师姓名不能为空'),
  body('gender').notEmpty().withMessage('性别不能为空'),
  body('phone').notEmpty().withMessage('联系电话不能为空')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    const { id } = req.params;
    const { name, gender, phone, email, specialty, avatar, bio } = req.body;

    const [result] = await pool.execute(
      'UPDATE teachers SET name = ?, gender = ?, phone = ?, email = ?, specialty = ?, avatar = ?, bio = ? WHERE id = ?',
      [name, gender, phone, email, specialty, avatar, bio, id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '教师不存在'
      });
    }

    res.json({
      success: true,
      message: '教师更新成功'
    });
  } catch (error) {
    console.error('更新教师错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.delete('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [courses] = await pool.execute('SELECT id FROM courses WHERE teacher_id = ?', [id]);
    if (courses.length > 0) {
      return res.status(400).json({
        success: false,
        message: '该教师下还有课程，无法删除'
      });
    }

    const [result] = await pool.execute('DELETE FROM teachers WHERE id = ?', [id]);

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '教师不存在'
      });
    }

    res.json({
      success: true,
      message: '教师删除成功'
    });
  } catch (error) {
    console.error('删除教师错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
