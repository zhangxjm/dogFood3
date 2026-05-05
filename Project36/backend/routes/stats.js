const express = require('express');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const router = express.Router();

router.get('/dashboard', authenticateToken, async (req, res) => {
  try {
    const [studentCount] = await pool.execute('SELECT COUNT(*) as count FROM students');
    const [teacherCount] = await pool.execute('SELECT COUNT(*) as count FROM teachers');
    const [courseCount] = await pool.execute('SELECT COUNT(*) as count FROM courses');
    const [bookingTodayCount] = await pool.execute(
      'SELECT COUNT(*) as count FROM bookings WHERE booking_date = CURDATE() AND status != "已取消"'
    );
    const [checkInTodayCount] = await pool.execute(
      'SELECT COUNT(*) as count FROM check_ins WHERE DATE(check_in_time) = CURDATE()'
    );
    const [artworkCount] = await pool.execute('SELECT COUNT(*) as count FROM artworks');

    const [totalHours] = await pool.execute(
      'SELECT SUM(total_hours) as total, SUM(used_hours) as used, SUM(remaining_hours) as remaining FROM students'
    );

    const [recentBookings] = await pool.execute(`
      SELECT b.*, s.name as student_name, c.name as course_name 
      FROM bookings b
      LEFT JOIN students s ON b.student_id = s.id
      LEFT JOIN courses c ON b.course_id = c.id
      ORDER BY b.created_at DESC
      LIMIT 10
    `);

    const [recentArtworks] = await pool.execute(`
      SELECT a.*, s.name as student_name
      FROM artworks a
      LEFT JOIN students s ON a.student_id = s.id
      ORDER BY a.created_at DESC
      LIMIT 6
    `);

    res.json({
      success: true,
      data: {
        student_count: studentCount[0].count,
        teacher_count: teacherCount[0].count,
        course_count: courseCount[0].count,
        booking_today_count: bookingTodayCount[0].count,
        checkin_today_count: checkInTodayCount[0].count,
        artwork_count: artworkCount[0].count,
        total_hours: {
          total: totalHours[0].total || 0,
          used: totalHours[0].used || 0,
          remaining: totalHours[0].remaining || 0
        },
        recent_bookings: recentBookings,
        recent_artworks: recentArtworks
      }
    });
  } catch (error) {
    console.error('获取仪表盘数据错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/hours', authenticateToken, async (req, res) => {
  try {
    const { student_id, month } = req.query;

    let sql = `
      SELECT hs.*, s.name as student_name
      FROM hour_stats hs
      LEFT JOIN students s ON hs.student_id = s.id
      WHERE 1=1
    `;
    const params = [];

    if (student_id) {
      sql += ' AND hs.student_id = ?';
      params.push(student_id);
    }
    if (month) {
      sql += ' AND hs.month = ?';
      params.push(month);
    }
    sql += ' ORDER BY hs.month DESC';

    const [rows] = await pool.execute(sql, params);
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取课时统计错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/courses-popular', authenticateToken, async (req, res) => {
  try {
    const [rows] = await pool.execute(`
      SELECT c.id, c.name, c.price, COUNT(b.id) as booking_count
      FROM courses c
      LEFT JOIN bookings b ON c.id = b.course_id
      GROUP BY c.id, c.name, c.price
      ORDER BY booking_count DESC
      LIMIT 10
    `);

    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取热门课程错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/teachers-performance', authenticateToken, async (req, res) => {
  try {
    const [rows] = await pool.execute(`
      SELECT t.id, t.name, t.specialty, 
             COUNT(DISTINCT c.id) as course_count,
             COUNT(DISTINCT b.id) as booking_count,
             COUNT(DISTINCT a.id) as artwork_count
      FROM teachers t
      LEFT JOIN courses c ON t.id = c.teacher_id
      LEFT JOIN bookings b ON c.id = b.course_id
      LEFT JOIN artworks a ON t.id = a.teacher_id
      GROUP BY t.id, t.name, t.specialty
      ORDER BY booking_count DESC
    `);

    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取教师绩效错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/monthly-revenue', authenticateToken, async (req, res) => {
  try {
    const { year } = req.query || { year: new Date().getFullYear() };
    
    const [rows] = await pool.execute(`
      SELECT 
        DATE_FORMAT(booking_date, '%Y-%m') as month,
        COUNT(*) as booking_count,
        SUM(c.price) as total_revenue
      FROM bookings b
      LEFT JOIN courses c ON b.course_id = c.id
      WHERE YEAR(booking_date) = ?
      GROUP BY DATE_FORMAT(booking_date, '%Y-%m')
      ORDER BY month
    `, [year]);

    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取月度营收错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
