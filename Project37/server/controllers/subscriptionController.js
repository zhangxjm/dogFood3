const db = require('../config/database');
const moment = require('moment');

const getUserSubscriptions = async (req, res) => {
  try {
    const userId = req.user.id;
    const { status } = req.query;
    
    let sql = `
      SELECT s.*, p.name as package_name, p.description as package_description, 
             p.price as package_price, p.duration as package_duration
      FROM subscriptions s
      LEFT JOIN packages p ON s.package_id = p.id
      WHERE s.user_id = ?
    `;
    const params = [userId];

    if (status) {
      sql += ' AND s.status = ?';
      params.push(status);
    }

    sql += ' ORDER BY s.created_at DESC';

    const [subscriptions] = await db.execute(sql, params);

    res.json({
      success: true,
      data: subscriptions
    });
  } catch (error) {
    console.error('获取用户订阅列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const createSubscription = async (req, res) => {
  try {
    const userId = req.user.id;
    const { packageId } = req.body;

    if (!packageId) {
      return res.status(400).json({
        success: false,
        message: '套餐ID不能为空'
      });
    }

    const [packages] = await db.execute(
      'SELECT * FROM packages WHERE id = ? AND status = ?',
      [packageId, 'active']
    );

    if (packages.length === 0) {
      return res.status(404).json({
        success: false,
        message: '套餐不存在或已下架'
      });
    }

    const pkg = packages[0];
    const startDate = moment().format('YYYY-MM-DD');
    const endDate = moment().add(pkg.duration, 'days').format('YYYY-MM-DD');

    const [result] = await db.execute(
      `INSERT INTO subscriptions (user_id, package_id, start_date, end_date, status, total_amount)
       VALUES (?, ?, ?, ?, ?, ?)`,
      [userId, packageId, startDate, endDate, 'active', pkg.price]
    );

    res.status(201).json({
      success: true,
      message: '订阅创建成功',
      data: {
        id: result.insertId,
        package_id: packageId,
        start_date: startDate,
        end_date: endDate,
        total_amount: pkg.price
      }
    });
  } catch (error) {
    console.error('创建订阅错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getSubscriptionById = async (req, res) => {
  try {
    const { id } = req.params;
    const userId = req.user.id;

    const [subscriptions] = await db.execute(
      `SELECT s.*, p.name as package_name, p.description as package_description, 
              p.price as package_price, p.duration as package_duration
       FROM subscriptions s
       LEFT JOIN packages p ON s.package_id = p.id
       WHERE s.id = ? AND s.user_id = ?`,
      [id, userId]
    );

    if (subscriptions.length === 0) {
      return res.status(404).json({
        success: false,
        message: '订阅不存在'
      });
    }

    const [orders] = await db.execute(
      `SELECT o.* FROM orders o
       WHERE o.subscription_id = ?
       ORDER BY o.created_at DESC`,
      [id]
    );

    res.json({
      success: true,
      data: {
        ...subscriptions[0],
        orders
      }
    });
  } catch (error) {
    console.error('获取订阅详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const updateSubscriptionStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;
    const userId = req.user.id;

    if (!['paused', 'cancelled'].includes(status)) {
      return res.status(400).json({
        success: false,
        message: '无效的状态值'
      });
    }

    const [result] = await db.execute(
      'UPDATE subscriptions SET status = ? WHERE id = ? AND user_id = ?',
      [status, id, userId]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '订阅不存在'
      });
    }

    res.json({
      success: true,
      message: '订阅状态更新成功'
    });
  } catch (error) {
    console.error('更新订阅状态错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getAllSubscriptions = async (req, res) => {
  try {
    const { status, page = 1, pageSize = 10 } = req.query;
    const pageNum = parseInt(page) || 1;
    const sizeNum = parseInt(pageSize) || 10;
    const offset = (pageNum - 1) * sizeNum;
    
    let countSql = 'SELECT COUNT(*) as total FROM subscriptions WHERE 1=1';
    let sql = `
      SELECT s.*, p.name as package_name, p.price as package_price,
             u.username, u.email
      FROM subscriptions s
      LEFT JOIN packages p ON s.package_id = p.id
      LEFT JOIN users u ON s.user_id = u.id
      WHERE 1=1
    `;
    const params = [];

    if (status) {
      countSql += ' AND status = ?';
      sql += ' AND s.status = ?';
      params.push(status);
    }

    sql += ' ORDER BY s.created_at DESC LIMIT ? OFFSET ?';
    const countParams = [...params];
    const queryParams = [...params, sizeNum, offset];

    const [countResult] = await db.query(countSql, countParams);
    const [subscriptions] = await db.query(sql, queryParams);

    res.json({
      success: true,
      data: {
        list: subscriptions,
        total: countResult[0].total,
        page: pageNum,
        pageSize: sizeNum
      }
    });
  } catch (error) {
    console.error('获取所有订阅列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

module.exports = {
  getUserSubscriptions,
  createSubscription,
  getSubscriptionById,
  updateSubscriptionStatus,
  getAllSubscriptions
};
