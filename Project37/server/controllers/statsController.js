const db = require('../config/database');

const getDashboardStats = async (req, res) => {
  try {
    const [userCountResult] = await db.query(
      'SELECT COUNT(*) as count FROM users WHERE role = ?',
      ['user']
    );

    const [orderCountResult] = await db.query(
      'SELECT COUNT(*) as count FROM orders'
    );

    const [activeSubscriptionResult] = await db.query(
      'SELECT COUNT(*) as count FROM subscriptions WHERE status = ?',
      ['active']
    );

    const [totalRevenueResult] = await db.query(
      "SELECT COALESCE(SUM(total_amount), 0) as total FROM orders WHERE status IN ('paid', 'shipped', 'delivered')"
    );

    const [recentOrders] = await db.query(
      `SELECT o.*, u.username, p.name as package_name
       FROM orders o
       LEFT JOIN users u ON o.user_id = u.id
       LEFT JOIN subscriptions s ON o.subscription_id = s.id
       LEFT JOIN packages p ON s.package_id = p.id
       ORDER BY o.created_at DESC
       LIMIT 10`
    );

    const [orderStats] = await db.query(
      `SELECT status, COUNT(*) as count 
       FROM orders 
       GROUP BY status`
    );

    const [monthlyRevenue] = await db.query(
      `SELECT 
         DATE_FORMAT(created_at, '%Y-%m') as month,
         COALESCE(SUM(total_amount), 0) as revenue
       FROM orders 
       WHERE status IN ('paid', 'shipped', 'delivered')
       GROUP BY DATE_FORMAT(created_at, '%Y-%m')
       ORDER BY month DESC
       LIMIT 12`
    );

    res.json({
      success: true,
      data: {
        userCount: userCountResult[0].count,
        orderCount: orderCountResult[0].count,
        activeSubscriptions: activeSubscriptionResult[0].count,
        totalRevenue: totalRevenueResult[0].total,
        recentOrders,
        orderStats,
        monthlyRevenue: monthlyRevenue.reverse()
      }
    });
  } catch (error) {
    console.error('获取统计数据错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getOrderStats = async (req, res) => {
  try {
    const { startDate, endDate } = req.query;
    
    let sql = `
      SELECT 
        DATE(created_at) as date,
        COUNT(*) as order_count,
        COALESCE(SUM(total_amount), 0) as total_amount
      FROM orders 
      WHERE 1=1
    `;
    const params = [];

    if (startDate) {
      sql += ' AND DATE(created_at) >= ?';
      params.push(startDate);
    }
    if (endDate) {
      sql += ' AND DATE(created_at) <= ?';
      params.push(endDate);
    }

    sql += ' GROUP BY DATE(created_at) ORDER BY date DESC LIMIT 30';

    const [results] = await db.query(sql, params);

    res.json({
      success: true,
      data: results
    });
  } catch (error) {
    console.error('获取订单统计错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getSubscriptionStats = async (req, res) => {
  try {
    const [statusStats] = await db.query(
      `SELECT status, COUNT(*) as count 
       FROM subscriptions 
       GROUP BY status`
    );

    const [packageStats] = await db.query(
      `SELECT p.name, COUNT(s.id) as subscription_count
       FROM subscriptions s
       LEFT JOIN packages p ON s.package_id = p.id
       GROUP BY p.id, p.name`
    );

    res.json({
      success: true,
      data: {
        statusStats,
        packageStats
      }
    });
  } catch (error) {
    console.error('获取订阅统计错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

module.exports = {
  getDashboardStats,
  getOrderStats,
  getSubscriptionStats
};
