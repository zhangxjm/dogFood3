const pool = require('../config/database');
const moment = require('moment');

const getDashboardStats = async (req, res) => {
  try {
    const today = moment().format('YYYY-MM-DD');
    const startOfMonth = moment().startOf('month').format('YYYY-MM-DD');
    const endOfMonth = moment().endOf('month').format('YYYY-MM-DD');

    const [todayStats] = await pool.query(
      `SELECT 
        COUNT(*) as today_appointments,
        COALESCE(SUM(actual_amount), 0) as today_revenue
       FROM consumption_records 
       WHERE DATE(created_at) = ?`,
      [today]
    );

    const [monthStats] = await pool.query(
      `SELECT 
        COUNT(*) as month_appointments,
        COALESCE(SUM(actual_amount), 0) as month_revenue
       FROM consumption_records 
       WHERE DATE(created_at) BETWEEN ? AND ?`,
      [startOfMonth, endOfMonth]
    );

    const [totalMembers] = await pool.query(
      'SELECT COUNT(*) as count FROM members WHERE status = "active"'
    );

    const [totalAppointments] = await pool.query(
      `SELECT COUNT(*) as count FROM appointments 
       WHERE status IN ('pending', 'confirmed')`
    );

    const [pendingAppointments] = await pool.query(
      `SELECT COUNT(*) as count FROM appointments 
       WHERE status = 'pending' AND appointment_date >= ?`,
      [today]
    );

    res.json({
      success: true,
      data: {
        today_revenue: parseFloat(todayStats[0].today_revenue) || 0,
        today_appointments: todayStats[0].today_appointments || 0,
        month_revenue: parseFloat(monthStats[0].month_revenue) || 0,
        month_appointments: monthStats[0].month_appointments || 0,
        total_members: totalMembers[0].count || 0,
        pending_appointments: pendingAppointments[0].count || 0
      }
    });

  } catch (error) {
    console.error('获取仪表板统计错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getRevenueStats = async (req, res) => {
  try {
    const { period = 'month', start_date, end_date } = req.query;

    let groupBy;
    let dateFormat;
    let defaultStart;
    let defaultEnd;

    switch (period) {
      case 'day':
        groupBy = 'DATE(created_at)';
        dateFormat = '%Y-%m-%d';
        defaultStart = moment().subtract(7, 'days').format('YYYY-MM-DD');
        defaultEnd = moment().format('YYYY-MM-DD');
        break;
      case 'month':
        groupBy = 'YEAR(created_at), MONTH(created_at)';
        dateFormat = '%Y-%m';
        defaultStart = moment().subtract(12, 'months').format('YYYY-MM-DD');
        defaultEnd = moment().format('YYYY-MM-DD');
        break;
      case 'year':
        groupBy = 'YEAR(created_at)';
        dateFormat = '%Y';
        defaultStart = moment().subtract(5, 'years').format('YYYY-MM-DD');
        defaultEnd = moment().format('YYYY-MM-DD');
        break;
      default:
        groupBy = 'YEAR(created_at), MONTH(created_at)';
        dateFormat = '%Y-%m';
        defaultStart = moment().subtract(12, 'months').format('YYYY-MM-DD');
        defaultEnd = moment().format('YYYY-MM-DD');
    }

    const start = start_date || defaultStart;
    const end = end_date || defaultEnd;

    const [revenueData] = await pool.query(
      `SELECT 
        DATE_FORMAT(created_at, ?) as period,
        COUNT(*) as total_count,
        COALESCE(SUM(actual_amount), 0) as total_revenue,
        COALESCE(AVG(actual_amount), 0) as avg_amount
       FROM consumption_records 
       WHERE DATE(created_at) BETWEEN ? AND ?
       GROUP BY ${groupBy}
       ORDER BY period`,
      [dateFormat, start, end]
    );

    const [paymentStats] = await pool.query(
      `SELECT 
        payment_method,
        COUNT(*) as count,
        COALESCE(SUM(actual_amount), 0) as total_amount
       FROM consumption_records 
       WHERE DATE(created_at) BETWEEN ? AND ?
       GROUP BY payment_method`,
      [start, end]
    );

    res.json({
      success: true,
      data: {
        period: period,
        start_date: start,
        end_date: end,
        revenue_data: revenueData.map(item => ({
          period: item.period,
          total_count: item.total_count,
          total_revenue: parseFloat(item.total_revenue),
          avg_amount: parseFloat(item.avg_amount)
        })),
        payment_stats: paymentStats.map(item => ({
          payment_method: item.payment_method,
          count: item.count,
          total_amount: parseFloat(item.total_amount)
        }))
      }
    });

  } catch (error) {
    console.error('获取营收统计错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getServiceStats = async (req, res) => {
  try {
    const { start_date, end_date } = req.query;

    const defaultStart = moment().subtract(30, 'days').format('YYYY-MM-DD');
    const defaultEnd = moment().format('YYYY-MM-DD');

    const start = start_date || defaultStart;
    const end = end_date || defaultEnd;

    const [serviceStats] = await pool.query(
      `SELECT 
        s.id,
        s.name,
        s.category,
        s.price,
        COUNT(cr.id) as total_count,
        COALESCE(SUM(cr.actual_amount), 0) as total_revenue
       FROM services s
       LEFT JOIN consumption_records cr ON s.id = cr.service_id 
         AND DATE(cr.created_at) BETWEEN ? AND ?
       WHERE s.status = 'active'
       GROUP BY s.id, s.name, s.category, s.price
       ORDER BY total_revenue DESC`,
      [start, end]
    );

    const [categoryStats] = await pool.query(
      `SELECT 
        s.category,
        COUNT(cr.id) as total_count,
        COALESCE(SUM(cr.actual_amount), 0) as total_revenue
       FROM services s
       LEFT JOIN consumption_records cr ON s.id = cr.service_id 
         AND DATE(cr.created_at) BETWEEN ? AND ?
       WHERE s.status = 'active'
       GROUP BY s.category`,
      [start, end]
    );

    res.json({
      success: true,
      data: {
        start_date: start,
        end_date: end,
        service_stats: serviceStats.map(item => ({
          id: item.id,
          name: item.name,
          category: item.category,
          price: parseFloat(item.price),
          total_count: item.total_count,
          total_revenue: parseFloat(item.total_revenue)
        })),
        category_stats: categoryStats.map(item => ({
          category: item.category,
          total_count: item.total_count,
          total_revenue: parseFloat(item.total_revenue)
        }))
      }
    });

  } catch (error) {
    console.error('获取服务统计错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getTechnicianStats = async (req, res) => {
  try {
    const { start_date, end_date } = req.query;

    const defaultStart = moment().subtract(30, 'days').format('YYYY-MM-DD');
    const defaultEnd = moment().format('YYYY-MM-DD');

    const start = start_date || defaultStart;
    const end = end_date || defaultEnd;

    const [techStats] = await pool.query(
      `SELECT 
        t.id,
        t.name,
        t.phone,
        COUNT(cr.id) as total_count,
        COALESCE(SUM(cr.actual_amount), 0) as total_revenue,
        COALESCE(AVG(cr.actual_amount), 0) as avg_amount
       FROM technicians t
       LEFT JOIN consumption_records cr ON t.id = cr.technician_id 
         AND DATE(cr.created_at) BETWEEN ? AND ?
       WHERE t.status = 'active'
       GROUP BY t.id, t.name, t.phone
       ORDER BY total_revenue DESC`,
      [start, end]
    );

    res.json({
      success: true,
      data: {
        start_date: start,
        end_date: end,
        technician_stats: techStats.map(item => ({
          id: item.id,
          name: item.name,
          phone: item.phone,
          total_count: item.total_count,
          total_revenue: parseFloat(item.total_revenue),
          avg_amount: parseFloat(item.avg_amount)
        }))
      }
    });

  } catch (error) {
    console.error('获取技师统计错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getMemberStats = async (req, res) => {
  try {
    const [levelStats] = await pool.query(
      `SELECT 
        level,
        COUNT(*) as count,
        COALESCE(SUM(balance), 0) as total_balance,
        COALESCE(SUM(points), 0) as total_points
       FROM members 
       WHERE status = 'active'
       GROUP BY level`
    );

    const [growthStats] = await pool.query(
      `SELECT 
        DATE_FORMAT(created_at, '%Y-%m') as month,
        COUNT(*) as new_members
       FROM members 
       WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)
       GROUP BY YEAR(created_at), MONTH(created_at)
       ORDER BY month`
    );

    res.json({
      success: true,
      data: {
        level_stats: levelStats.map(item => ({
          level: item.level,
          count: item.count,
          total_balance: parseFloat(item.total_balance),
          total_points: item.total_points
        })),
        growth_stats: growthStats.map(item => ({
          month: item.month,
          new_members: item.new_members
        }))
      }
    });

  } catch (error) {
    console.error('获取会员统计错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getAppointmentTrend = async (req, res) => {
  try {
    const { period = 'month' } = req.query;

    let dateFormat;
    let interval;

    switch (period) {
      case 'day':
        dateFormat = '%Y-%m-%d';
        interval = 7;
        break;
      case 'week':
        dateFormat = '%Y-%u';
        interval = 12;
        break;
      case 'month':
        dateFormat = '%Y-%m';
        interval = 12;
        break;
      default:
        dateFormat = '%Y-%m';
        interval = 12;
    }

    const [trendData] = await pool.query(
      `SELECT 
        DATE_FORMAT(appointment_date, ?) as period,
        COUNT(*) as total_count,
        SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending,
        SUM(CASE WHEN status = 'confirmed' THEN 1 ELSE 0 END) as confirmed,
        SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed,
        SUM(CASE WHEN status = 'cancelled' THEN 1 ELSE 0 END) as cancelled,
        SUM(CASE WHEN status = 'no_show' THEN 1 ELSE 0 END) as no_show
       FROM appointments 
       WHERE appointment_date >= DATE_SUB(CURDATE(), INTERVAL ? ${period === 'day' ? 'DAY' : period === 'week' ? 'WEEK' : 'MONTH'})
       GROUP BY ${period === 'day' ? 'appointment_date' : period === 'week' ? 'YEAR(appointment_date), WEEK(appointment_date)' : 'YEAR(appointment_date), MONTH(appointment_date)'}
       ORDER BY period`,
      [dateFormat, interval]
    );

    res.json({
      success: true,
      data: {
        period: period,
        trend_data: trendData.map(item => ({
          period: item.period,
          total_count: item.total_count,
          pending: item.pending,
          confirmed: item.confirmed,
          completed: item.completed,
          cancelled: item.cancelled,
          no_show: item.no_show
        }))
      }
    });

  } catch (error) {
    console.error('获取预约趋势错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

module.exports = {
  getDashboardStats,
  getRevenueStats,
  getServiceStats,
  getTechnicianStats,
  getMemberStats,
  getAppointmentTrend
};
