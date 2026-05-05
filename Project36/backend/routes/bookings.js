const express = require('express');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const router = express.Router();

router.get('/', authenticateToken, async (req, res) => {
  try {
    const { student_id, course_id, status, date } = req.query;
    let sql = `
      SELECT b.*, s.name as student_name, c.name as course_name, t.name as teacher_name
      FROM bookings b
      LEFT JOIN students s ON b.student_id = s.id
      LEFT JOIN courses c ON b.course_id = c.id
      LEFT JOIN teachers t ON c.teacher_id = t.id
      WHERE 1=1
    `;
    const params = [];

    if (student_id) {
      sql += ' AND b.student_id = ?';
      params.push(student_id);
    }
    if (course_id) {
      sql += ' AND b.course_id = ?';
      params.push(course_id);
    }
    if (status) {
      sql += ' AND b.status = ?';
      params.push(status);
    }
    if (date) {
      sql += ' AND b.booking_date = ?';
      params.push(date);
    }
    sql += ' ORDER BY b.booking_date DESC, b.start_time DESC';

    const [rows] = await pool.execute(sql, params);
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取预约列表错误:', error);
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
      SELECT b.*, s.name as student_name, c.name as course_name, t.name as teacher_name
      FROM bookings b
      LEFT JOIN students s ON b.student_id = s.id
      LEFT JOIN courses c ON b.course_id = c.id
      LEFT JOIN teachers t ON c.teacher_id = t.id
      WHERE b.id = ?
    `, [id]);
    
    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    res.json({
      success: true,
      data: rows[0]
    });
  } catch (error) {
    console.error('获取预约详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.post('/', authenticateToken, [
  body('student_id').notEmpty().withMessage('学员ID不能为空'),
  body('course_id').notEmpty().withMessage('课程ID不能为空'),
  body('booking_date').notEmpty().withMessage('预约日期不能为空'),
  body('start_time').notEmpty().withMessage('开始时间不能为空'),
  body('end_time').notEmpty().withMessage('结束时间不能为空')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    const { student_id, course_id, booking_date, start_time, end_time, hours_used } = req.body;

    const [students] = await pool.execute('SELECT * FROM students WHERE id = ?', [student_id]);
    if (students.length === 0) {
      return res.status(400).json({
        success: false,
        message: '学员不存在'
      });
    }

    const [courses] = await pool.execute('SELECT * FROM courses WHERE id = ?', [course_id]);
    if (courses.length === 0) {
      return res.status(400).json({
        success: false,
        message: '课程不存在'
      });
    }

    const [result] = await pool.execute(
      `INSERT INTO bookings (student_id, course_id, booking_date, start_time, end_time, hours_used) 
       VALUES (?, ?, ?, ?, ?, ?)`,
      [student_id, course_id, booking_date, start_time, end_time, hours_used]
    );

    res.status(201).json({
      success: true,
      message: '预约创建成功',
      data: { id: result.insertId }
    });
  } catch (error) {
    console.error('创建预约错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;
    const { student_id, course_id, booking_date, start_time, end_time, status, hours_used } = req.body;

    const [bookings] = await pool.execute('SELECT * FROM bookings WHERE id = ?', [id]);
    if (bookings.length === 0) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    const [result] = await pool.execute(
      `UPDATE bookings SET student_id = ?, course_id = ?, booking_date = ?, 
       start_time = ?, end_time = ?, status = ?, hours_used = ? WHERE id = ?`,
      [student_id, course_id, booking_date, start_time, end_time, status, hours_used, id]
    );

    res.json({
      success: true,
      message: '预约更新成功'
    });
  } catch (error) {
    console.error('更新预约错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id/confirm', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [bookings] = await pool.execute('SELECT * FROM bookings WHERE id = ?', [id]);
    if (bookings.length === 0) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    await pool.execute('UPDATE bookings SET status = ? WHERE id = ?', ['已确认', id]);

    res.json({
      success: true,
      message: '预约确认成功'
    });
  } catch (error) {
    console.error('确认预约错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id/cancel', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [bookings] = await pool.execute('SELECT * FROM bookings WHERE id = ?', [id]);
    if (bookings.length === 0) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    await pool.execute('UPDATE bookings SET status = ? WHERE id = ?', ['已取消', id]);

    res.json({
      success: true,
      message: '预约取消成功'
    });
  } catch (error) {
    console.error('取消预约错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.delete('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [checkIns] = await pool.execute('SELECT id FROM check_ins WHERE booking_id = ?', [id]);
    if (checkIns.length > 0) {
      return res.status(400).json({
        success: false,
        message: '该预约下还有打卡记录，无法删除'
      });
    }

    const [result] = await pool.execute('DELETE FROM bookings WHERE id = ?', [id]);

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    res.json({
      success: true,
      message: '预约删除成功'
    });
  } catch (error) {
    console.error('删除预约错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
