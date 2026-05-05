const express = require('express');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const router = express.Router();

router.get('/', authenticateToken, async (req, res) => {
  try {
    const [rows] = await pool.execute(`
      SELECT c.*, t.name as teacher_name, s.name as studio_name
      FROM courses c
      LEFT JOIN teachers t ON c.teacher_id = t.id
      LEFT JOIN studios s ON c.studio_id = s.id
      ORDER BY c.created_at DESC
    `);
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取课程列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;
    const [rows] = await pool.execute(`
      SELECT c.*, t.name as teacher_name, s.name as studio_name
      FROM courses c
      LEFT JOIN teachers t ON c.teacher_id = t.id
      LEFT JOIN studios s ON c.studio_id = s.id
      WHERE c.id = ?
    `, [id]);
    
    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: '课程不存在'
      });
    }

    res.json({
      success: true,
      data: rows[0]
    });
  } catch (error) {
    console.error('获取课程详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.post('/', authenticateToken, [
  body('name').notEmpty().withMessage('课程名称不能为空'),
  body('duration').notEmpty().isInt({ min: 1 }).withMessage('课程时长必须是大于0的整数')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    const { name, description, duration, teacher_id, studio_id, price, max_students, schedule } = req.body;

    const [result] = await pool.execute(
      `INSERT INTO courses (name, description, duration, teacher_id, studio_id, price, max_students, schedule) 
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
      [name, description, duration, teacher_id, studio_id, price, max_students, schedule ? JSON.stringify(schedule) : null]
    );

    res.status(201).json({
      success: true,
      message: '课程创建成功',
      data: { id: result.insertId }
    });
  } catch (error) {
    console.error('创建课程错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id', authenticateToken, [
  body('name').notEmpty().withMessage('课程名称不能为空'),
  body('duration').notEmpty().isInt({ min: 1 }).withMessage('课程时长必须是大于0的整数')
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
    const { name, description, duration, teacher_id, studio_id, price, max_students, schedule } = req.body;

    const [result] = await pool.execute(
      `UPDATE courses SET name = ?, description = ?, duration = ?, teacher_id = ?, 
       studio_id = ?, price = ?, max_students = ?, schedule = ? WHERE id = ?`,
      [name, description, duration, teacher_id, studio_id, price, max_students, schedule ? JSON.stringify(schedule) : null, id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '课程不存在'
      });
    }

    res.json({
      success: true,
      message: '课程更新成功'
    });
  } catch (error) {
    console.error('更新课程错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.delete('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [bookings] = await pool.execute('SELECT id FROM bookings WHERE course_id = ?', [id]);
    if (bookings.length > 0) {
      return res.status(400).json({
        success: false,
        message: '该课程下还有预约记录，无法删除'
      });
    }

    const [result] = await pool.execute('DELETE FROM courses WHERE id = ?', [id]);

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '课程不存在'
      });
    }

    res.json({
      success: true,
      message: '课程删除成功'
    });
  } catch (error) {
    console.error('删除课程错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
