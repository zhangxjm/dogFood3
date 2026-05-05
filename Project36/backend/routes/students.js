const express = require('express');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const router = express.Router();

router.get('/', authenticateToken, async (req, res) => {
  try {
    const [rows] = await pool.execute('SELECT * FROM students ORDER BY created_at DESC');
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取学员列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;
    const [rows] = await pool.execute('SELECT * FROM students WHERE id = ?', [id]);
    
    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: '学员不存在'
      });
    }

    res.json({
      success: true,
      data: rows[0]
    });
  } catch (error) {
    console.error('获取学员详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.post('/', authenticateToken, [
  body('name').notEmpty().withMessage('学员姓名不能为空'),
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

    const { name, gender, phone, email, age, total_hours = 0, used_hours = 0, remaining_hours = 0 } = req.body;

    const [result] = await pool.execute(
      'INSERT INTO students (name, gender, phone, email, age, total_hours, used_hours, remaining_hours) VALUES (?, ?, ?, ?, ?, ?, ?, ?)',
      [name, gender, phone, email, age, total_hours, used_hours, remaining_hours]
    );

    res.status(201).json({
      success: true,
      message: '学员创建成功',
      data: { id: result.insertId }
    });
  } catch (error) {
    console.error('创建学员错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id', authenticateToken, [
  body('name').notEmpty().withMessage('学员姓名不能为空'),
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
    const { name, gender, phone, email, age, total_hours, used_hours, remaining_hours } = req.body;

    const [result] = await pool.execute(
      'UPDATE students SET name = ?, gender = ?, phone = ?, email = ?, age = ?, total_hours = ?, used_hours = ?, remaining_hours = ? WHERE id = ?',
      [name, gender, phone, email, age, total_hours, used_hours, remaining_hours, id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '学员不存在'
      });
    }

    res.json({
      success: true,
      message: '学员更新成功'
    });
  } catch (error) {
    console.error('更新学员错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id/recharge', authenticateToken, [
  body('hours').notEmpty().isInt({ min: 1 }).withMessage('充值课时必须是大于0的整数')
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
    const { hours } = req.body;

    const [students] = await pool.execute('SELECT * FROM students WHERE id = ?', [id]);
    if (students.length === 0) {
      return res.status(404).json({
        success: false,
        message: '学员不存在'
      });
    }

    const student = students[0];
    const newTotalHours = student.total_hours + hours;
    const newRemainingHours = student.remaining_hours + hours;

    await pool.execute(
      'UPDATE students SET total_hours = ?, remaining_hours = ? WHERE id = ?',
      [newTotalHours, newRemainingHours, id]
    );

    res.json({
      success: true,
      message: '课时充值成功',
      data: {
        total_hours: newTotalHours,
        remaining_hours: newRemainingHours
      }
    });
  } catch (error) {
    console.error('课时充值错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.delete('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [bookings] = await pool.execute('SELECT id FROM bookings WHERE student_id = ?', [id]);
    if (bookings.length > 0) {
      return res.status(400).json({
        success: false,
        message: '该学员下还有预约记录，无法删除'
      });
    }

    const [result] = await pool.execute('DELETE FROM students WHERE id = ?', [id]);

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '学员不存在'
      });
    }

    res.json({
      success: true,
      message: '学员删除成功'
    });
  } catch (error) {
    console.error('删除学员错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
