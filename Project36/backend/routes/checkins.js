const express = require('express');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const router = express.Router();

router.get('/', authenticateToken, async (req, res) => {
  try {
    const { student_id, date } = req.query;
    let sql = `
      SELECT ci.*, s.name as student_name, b.booking_date, c.name as course_name
      FROM check_ins ci
      LEFT JOIN students s ON ci.student_id = s.id
      LEFT JOIN bookings b ON ci.booking_id = b.id
      LEFT JOIN courses c ON b.course_id = c.id
      WHERE 1=1
    `;
    const params = [];

    if (student_id) {
      sql += ' AND ci.student_id = ?';
      params.push(student_id);
    }
    if (date) {
      sql += ' AND DATE(ci.check_in_time) = ?';
      params.push(date);
    }
    sql += ' ORDER BY ci.check_in_time DESC';

    const [rows] = await pool.execute(sql, params);
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取打卡记录错误:', error);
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
      SELECT ci.*, s.name as student_name, b.booking_date, c.name as course_name
      FROM check_ins ci
      LEFT JOIN students s ON ci.student_id = s.id
      LEFT JOIN bookings b ON ci.booking_id = b.id
      LEFT JOIN courses c ON b.course_id = c.id
      WHERE ci.id = ?
    `, [id]);
    
    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: '打卡记录不存在'
      });
    }

    res.json({
      success: true,
      data: rows[0]
    });
  } catch (error) {
    console.error('获取打卡详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.post('/', authenticateToken, [
  body('student_id').notEmpty().withMessage('学员ID不能为空')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    const { student_id, booking_id } = req.body;

    const [students] = await pool.execute('SELECT * FROM students WHERE id = ?', [student_id]);
    if (students.length === 0) {
      return res.status(400).json({
        success: false,
        message: '学员不存在'
      });
    }

    const [existing] = await pool.execute(
      `SELECT * FROM check_ins WHERE student_id = ? AND DATE(check_in_time) = CURDATE() AND status = '已打卡'`,
      [student_id]
    );

    if (existing.length > 0) {
      return res.status(400).json({
        success: false,
        message: '该学员今日已打卡'
      });
    }

    const [result] = await pool.execute(
      'INSERT INTO check_ins (student_id, booking_id) VALUES (?, ?)',
      [student_id, booking_id]
    );

    res.status(201).json({
      success: true,
      message: '打卡成功',
      data: { id: result.insertId }
    });
  } catch (error) {
    console.error('打卡错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id/checkout', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [checkIns] = await pool.execute('SELECT * FROM check_ins WHERE id = ?', [id]);
    if (checkIns.length === 0) {
      return res.status(404).json({
        success: false,
        message: '打卡记录不存在'
      });
    }

    const checkIn = checkIns[0];
    if (checkIn.status === '已签退') {
      return res.status(400).json({
        success: false,
        message: '该打卡记录已签退'
      });
    }

    const checkInTime = new Date(checkIn.check_in_time);
    const checkOutTime = new Date();
    const hoursDiff = (checkOutTime - checkInTime) / (1000 * 60 * 60);
    const hoursCounted = Math.round(hoursDiff * 10) / 10;

    const [students] = await pool.execute('SELECT * FROM students WHERE id = ?', [checkIn.student_id]);
    if (students.length > 0) {
      const student = students[0];
      const newUsedHours = student.used_hours + hoursCounted;
      const newRemainingHours = Math.max(0, student.remaining_hours - hoursCounted);

      await pool.execute(
        'UPDATE students SET used_hours = ?, remaining_hours = ? WHERE id = ?',
        [newUsedHours, newRemainingHours, checkIn.student_id]
      );
    }

    await pool.execute(
      `UPDATE check_ins SET check_out_time = ?, status = ?, hours_counted = ? WHERE id = ?`,
      [checkOutTime, '已签退', hoursCounted, id]
    );

    res.json({
      success: true,
      message: '签退成功',
      data: { hours_counted: hoursCounted }
    });
  } catch (error) {
    console.error('签退错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.delete('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [result] = await pool.execute('DELETE FROM check_ins WHERE id = ?', [id]);

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '打卡记录不存在'
      });
    }

    res.json({
      success: true,
      message: '打卡记录删除成功'
    });
  } catch (error) {
    console.error('删除打卡记录错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
