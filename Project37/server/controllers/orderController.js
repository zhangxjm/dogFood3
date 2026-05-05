const db = require('../config/database');
const moment = require('moment');

const generateOrderNo = () => {
  const timestamp = moment().format('YYYYMMDDHHmmss');
  const random = Math.floor(Math.random() * 10000).toString().padStart(4, '0');
  return `SN${timestamp}${random}`;
};

const getUserOrders = async (req, res) => {
  try {
    const userId = req.user.id;
    const { status, page = 1, pageSize = 10 } = req.query;
    const pageNum = parseInt(page) || 1;
    const sizeNum = parseInt(pageSize) || 10;
    const offset = (pageNum - 1) * sizeNum;

    let countSql = 'SELECT COUNT(*) as total FROM orders WHERE user_id = ?';
    let sql = `
      SELECT o.*, p.name as package_name
      FROM orders o
      LEFT JOIN subscriptions s ON o.subscription_id = s.id
      LEFT JOIN packages p ON s.package_id = p.id
      WHERE o.user_id = ?
    `;
    const countParams = [userId];
    const params = [userId];

    if (status) {
      countSql += ' AND status = ?';
      sql += ' AND o.status = ?';
      countParams.push(status);
      params.push(status);
    }

    sql += ' ORDER BY o.created_at DESC LIMIT ? OFFSET ?';
    const queryParams = [...params, sizeNum, offset];

    const [countResult] = await db.query(countSql, countParams);
    const [orders] = await db.query(sql, queryParams);

    res.json({
      success: true,
      data: {
        list: orders,
        total: countResult[0].total,
        page: pageNum,
        pageSize: sizeNum
      }
    });
  } catch (error) {
    console.error('获取用户订单列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const createOrder = async (req, res) => {
  try {
    const userId = req.user.id;
    const { subscriptionId, address, phone, remark } = req.body;

    if (!address) {
      return res.status(400).json({
        success: false,
        message: '收货地址不能为空'
      });
    }

    let totalAmount = 0;
    let subscription = null;

    if (subscriptionId) {
      const [subscriptions] = await db.execute(
        `SELECT s.*, p.price 
         FROM subscriptions s 
         LEFT JOIN packages p ON s.package_id = p.id 
         WHERE s.id = ? AND s.user_id = ? AND s.status = ?`,
        [subscriptionId, userId, 'active']
      );

      if (subscriptions.length === 0) {
        return res.status(400).json({
          success: false,
          message: '订阅不存在或已失效'
        });
      }
      subscription = subscriptions[0];
      totalAmount = subscription.price;
    }

    const orderNo = generateOrderNo();

    const [result] = await db.execute(
      `INSERT INTO orders (order_no, user_id, subscription_id, total_amount, status, address, phone, remark)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
      [orderNo, userId, subscriptionId || null, totalAmount, 'pending', address, phone || null, remark || null]
    );

    res.status(201).json({
      success: true,
      message: '订单创建成功',
      data: {
        id: result.insertId,
        order_no: orderNo,
        total_amount: totalAmount,
        status: 'pending'
      }
    });
  } catch (error) {
    console.error('创建订单错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getOrderById = async (req, res) => {
  try {
    const { id } = req.params;
    const userId = req.user.id;

    const [orders] = await db.execute(
      `SELECT o.*, p.name as package_name, p.description as package_description
       FROM orders o
       LEFT JOIN subscriptions s ON o.subscription_id = s.id
       LEFT JOIN packages p ON s.package_id = p.id
       WHERE o.id = ? AND o.user_id = ?`,
      [id, userId]
    );

    if (orders.length === 0) {
      return res.status(404).json({
        success: false,
        message: '订单不存在'
      });
    }

    const [deliveries] = await db.execute(
      'SELECT * FROM deliveries WHERE order_id = ? ORDER BY created_at DESC',
      [id]
    );

    const [orderItems] = await db.execute(
      `SELECT oi.*, s.name, s.image, s.category 
       FROM order_items oi 
       LEFT JOIN snacks s ON oi.snack_id = s.id 
       WHERE oi.order_id = ?`,
      [id]
    );

    res.json({
      success: true,
      data: {
        ...orders[0],
        deliveries,
        items: orderItems
      }
    });
  } catch (error) {
    console.error('获取订单详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const updateOrderStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;
    const userId = req.user.id;

    if (!['paid', 'cancelled'].includes(status)) {
      return res.status(400).json({
        success: false,
        message: '无效的状态值'
      });
    }

    const [result] = await db.execute(
      'UPDATE orders SET status = ? WHERE id = ? AND user_id = ?',
      [status, id, userId]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '订单不存在'
      });
    }

    res.json({
      success: true,
      message: '订单状态更新成功'
    });
  } catch (error) {
    console.error('更新订单状态错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getAllOrders = async (req, res) => {
  try {
    const { status, page = 1, pageSize = 10 } = req.query;
    const pageNum = parseInt(page) || 1;
    const sizeNum = parseInt(pageSize) || 10;
    const offset = (pageNum - 1) * sizeNum;

    let countSql = 'SELECT COUNT(*) as total FROM orders WHERE 1=1';
    let sql = `
      SELECT o.*, u.username, u.email, p.name as package_name
      FROM orders o
      LEFT JOIN users u ON o.user_id = u.id
      LEFT JOIN subscriptions s ON o.subscription_id = s.id
      LEFT JOIN packages p ON s.package_id = p.id
      WHERE 1=1
    `;
    const params = [];

    if (status) {
      countSql += ' AND status = ?';
      sql += ' AND o.status = ?';
      params.push(status);
    }

    sql += ' ORDER BY o.created_at DESC LIMIT ? OFFSET ?';
    const countParams = [...params];
    const queryParams = [...params, sizeNum, offset];

    const [countResult] = await db.query(countSql, countParams);
    const [orders] = await db.query(sql, queryParams);

    res.json({
      success: true,
      data: {
        list: orders,
        total: countResult[0].total,
        page: pageNum,
        pageSize: sizeNum
      }
    });
  } catch (error) {
    console.error('获取所有订单列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const adminUpdateOrderStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    if (!['paid', 'shipped', 'delivered', 'cancelled'].includes(status)) {
      return res.status(400).json({
        success: false,
        message: '无效的状态值'
      });
    }

    const [result] = await db.execute(
      'UPDATE orders SET status = ? WHERE id = ?',
      [status, id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '订单不存在'
      });
    }

    res.json({
      success: true,
      message: '订单状态更新成功'
    });
  } catch (error) {
    console.error('管理员更新订单状态错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

module.exports = {
  getUserOrders,
  createOrder,
  getOrderById,
  updateOrderStatus,
  getAllOrders,
  adminUpdateOrderStatus
};
