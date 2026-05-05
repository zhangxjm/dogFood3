const db = require('../config/database');

const getDeliveries = async (req, res) => {
  try {
    const { orderId, status, page = 1, pageSize = 10 } = req.query;
    const pageNum = parseInt(page) || 1;
    const sizeNum = parseInt(pageSize) || 10;
    const offset = (pageNum - 1) * sizeNum;

    let countSql = 'SELECT COUNT(*) as total FROM deliveries WHERE 1=1';
    let sql = `
      SELECT d.*, o.order_no, o.address as order_address, 
             o.phone as order_phone, u.username
      FROM deliveries d
      LEFT JOIN orders o ON d.order_id = o.id
      LEFT JOIN users u ON o.user_id = u.id
      WHERE 1=1
    `;
    const params = [];

    if (orderId) {
      countSql += ' AND order_id = ?';
      sql += ' AND d.order_id = ?';
      params.push(orderId);
    }

    if (status) {
      countSql += ' AND status = ?';
      sql += ' AND d.status = ?';
      params.push(status);
    }

    sql += ' ORDER BY d.created_at DESC LIMIT ? OFFSET ?';
    const countParams = [...params];
    const queryParams = [...params, sizeNum, offset];

    const [countResult] = await db.query(countSql, countParams);
    const [deliveries] = await db.query(sql, queryParams);

    res.json({
      success: true,
      data: {
        list: deliveries,
        total: countResult[0].total,
        page: pageNum,
        pageSize: sizeNum
      }
    });
  } catch (error) {
    console.error('获取配送列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const createDelivery = async (req, res) => {
  try {
    const { orderId, deliveryDate, deliveryCompany, trackingNo, address, remark } = req.body;

    if (!orderId) {
      return res.status(400).json({
        success: false,
        message: '订单ID不能为空'
      });
    }

    const [orders] = await db.query(
      'SELECT * FROM orders WHERE id = ?',
      [orderId]
    );

    if (orders.length === 0) {
      return res.status(404).json({
        success: false,
        message: '订单不存在'
      });
    }

    const [result] = await db.query(
      `INSERT INTO deliveries (order_id, delivery_date, delivery_company, tracking_no, status, address, remark)
       VALUES (?, ?, ?, ?, ?, ?, ?)`,
      [orderId, deliveryDate || null, deliveryCompany || null, trackingNo || null, 'pending', address || orders[0].address, remark || null]
    );

    res.status(201).json({
      success: true,
      message: '配送记录创建成功',
      data: {
        id: result.insertId,
        order_id: orderId
      }
    });
  } catch (error) {
    console.error('创建配送记录错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getDeliveryById = async (req, res) => {
  try {
    const { id } = req.params;

    const [deliveries] = await db.query(
      `SELECT d.*, o.order_no, o.address as order_address, 
              o.phone as order_phone, o.total_amount, o.status as order_status,
              u.username, u.email
       FROM deliveries d
       LEFT JOIN orders o ON d.order_id = o.id
       LEFT JOIN users u ON o.user_id = u.id
       WHERE d.id = ?`,
      [id]
    );

    if (deliveries.length === 0) {
      return res.status(404).json({
        success: false,
        message: '配送记录不存在'
      });
    }

    res.json({
      success: true,
      data: deliveries[0]
    });
  } catch (error) {
    console.error('获取配送详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const updateDelivery = async (req, res) => {
  try {
    const { id } = req.params;
    const { deliveryDate, deliveryCompany, trackingNo, status, address, remark } = req.body;

    const [result] = await db.query(
      `UPDATE deliveries 
       SET delivery_date = ?, delivery_company = ?, tracking_no = ?, 
           status = ?, address = ?, remark = ?
       WHERE id = ?`,
      [deliveryDate || null, deliveryCompany || null, trackingNo || null, 
       status || 'pending', address || null, remark || null, id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '配送记录不存在'
      });
    }

    res.json({
      success: true,
      message: '配送记录更新成功'
    });
  } catch (error) {
    console.error('更新配送记录错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const deleteDelivery = async (req, res) => {
  try {
    const { id } = req.params;

    const [result] = await db.query(
      'DELETE FROM deliveries WHERE id = ?',
      [id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '配送记录不存在'
      });
    }

    res.json({
      success: true,
      message: '配送记录删除成功'
    });
  } catch (error) {
    console.error('删除配送记录错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

module.exports = {
  getDeliveries,
  createDelivery,
  getDeliveryById,
  updateDelivery,
  deleteDelivery
};
