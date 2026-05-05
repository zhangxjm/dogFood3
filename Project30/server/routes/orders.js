const express = require('express');
const { body, param, query, validationResult } = require('express-validator');
const pool = require('../config/database');
const { auth, authorize } = require('../middleware/auth');

const router = express.Router();

router.get('/', auth, [
  query('status').optional().isString(),
  query('page').optional().isInt({ min: 1 }),
  query('limit').optional().isInt({ min: 1, max: 100 })
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { status, page = 1, limit = 10 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = parseInt(limit);
    const offsetNum = (pageNum - 1) * limitNum;
    const userId = parseInt(req.user.id);

    let conditions = [];
    let params = [];

    if (status) {
      conditions.push('o.status = ?');
      params.push(status);
    }

    if (req.user.role !== 'admin') {
      conditions.push('(o.publisher_id = ? OR o.runner_id = ? OR o.status = "published")');
      params.push(userId, userId);
    }

    const whereClause = conditions.length > 0 ? 'WHERE ' + conditions.join(' AND ') : '';

    const countSql = `
      SELECT COUNT(*) as total 
      FROM orders o
      LEFT JOIN users u_publisher ON o.publisher_id = u_publisher.id
      LEFT JOIN users u_runner ON o.runner_id = u_runner.id
      LEFT JOIN categories c ON o.category_id = c.id
      ${whereClause}
    `;
    
    const [countResult] = await pool.query(countSql, params);
    const total = countResult[0]?.total || 0;

    const selectSql = `
      SELECT o.*, 
             u_publisher.username as publisher_name,
             u_runner.username as runner_name,
             c.name as category_name
      FROM orders o
      LEFT JOIN users u_publisher ON o.publisher_id = u_publisher.id
      LEFT JOIN users u_runner ON o.runner_id = u_runner.id
      LEFT JOIN categories c ON o.category_id = c.id
      ${whereClause}
      ORDER BY o.created_at DESC 
      LIMIT ${limitNum} OFFSET ${offsetNum}
    `;
    
    const [orders] = await pool.query(selectSql, params);

    res.json({
      orders,
      pagination: {
        page: pageNum,
        limit: limitNum,
        total,
        pages: Math.ceil(total / limitNum)
      }
    });
  } catch (error) {
    next(error);
  }
});

router.get('/:id', auth, [
  param('id').isInt().withMessage('订单ID必须是数字')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const orderId = parseInt(req.params.id);
    const userId = parseInt(req.user.id);

    const [orders] = await pool.query(`
      SELECT o.*, 
             u_publisher.username as publisher_name,
             u_publisher.phone as publisher_phone,
             u_runner.username as runner_name,
             u_runner.phone as runner_phone,
             c.name as category_name
      FROM orders o
      LEFT JOIN users u_publisher ON o.publisher_id = u_publisher.id
      LEFT JOIN users u_runner ON o.runner_id = u_runner.id
      LEFT JOIN categories c ON o.category_id = c.id
      WHERE o.id = ?
    `, [orderId]);

    if (orders.length === 0) {
      return res.status(404).json({ message: '订单不存在' });
    }

    const order = orders[0];

    if (req.user.role !== 'admin' && 
        order.publisher_id !== userId && 
        order.runner_id !== userId) {
      return res.status(403).json({ message: '无权查看此订单' });
    }

    const [statusLogs] = await pool.query(`
      SELECT ol.*, u.username as operator_name
      FROM order_status_logs ol
      LEFT JOIN users u ON ol.operator_id = u.id
      WHERE ol.order_id = ?
      ORDER BY ol.created_at ASC
    `, [orderId]);

    res.json({ order, statusLogs });
  } catch (error) {
    next(error);
  }
});

router.post('/', auth, [
  body('title').notEmpty().withMessage('订单标题不能为空'),
  body('description').notEmpty().withMessage('订单描述不能为空'),
  body('reward').isFloat({ min: 0 }).withMessage('报酬必须是正数'),
  body('category_id').isInt().withMessage('请选择订单分类'),
  body('deadline').optional().isISO8601().withMessage('截止时间格式无效')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { 
      title, description, reward, category_id, 
      deadline, location_pickup, location_dropoff, 
      contact_name, contact_phone, contact_wechat 
    } = req.body;

    const userId = parseInt(req.user.id);
    const categoryId = parseInt(category_id);

    const [categories] = await pool.query(
      'SELECT id FROM categories WHERE id = ?',
      [categoryId]
    );

    if (categories.length === 0) {
      return res.status(400).json({ message: '分类不存在' });
    }

    const [result] = await pool.query(`
      INSERT INTO orders (
        publisher_id, title, description, reward, category_id,
        deadline, location_pickup, location_dropoff,
        contact_name, contact_phone, contact_wechat, status
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `, [
      userId, title, description, parseFloat(reward), categoryId,
      deadline || null, location_pickup || null, location_dropoff || null,
      contact_name || null, contact_phone || null, contact_wechat || null, 'published'
    ]);

    const orderId = result.insertId;

    await pool.query(`
      INSERT INTO order_status_logs (order_id, operator_id, status, description)
      VALUES (?, ?, ?, ?)
    `, [orderId, userId, 'published', '订单已发布']);

    res.status(201).json({
      message: '订单发布成功',
      orderId
    });
  } catch (error) {
    next(error);
  }
});

router.post('/:id/take', auth, [
  param('id').isInt().withMessage('订单ID必须是数字')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const orderId = parseInt(req.params.id);
    const userId = parseInt(req.user.id);

    const [orders] = await pool.query(
      'SELECT * FROM orders WHERE id = ?',
      [orderId]
    );

    if (orders.length === 0) {
      return res.status(404).json({ message: '订单不存在' });
    }

    const order = orders[0];

    if (order.status !== 'published') {
      return res.status(400).json({ message: '订单状态不允许接单' });
    }

    if (order.publisher_id === userId) {
      return res.status(400).json({ message: '不能接自己发布的订单' });
    }

    const conn = await pool.getConnection();
    try {
      await conn.beginTransaction();

      await conn.query(
        'UPDATE orders SET runner_id = ?, status = ?, accepted_at = NOW() WHERE id = ?',
        [userId, 'accepted', orderId]
      );

      await conn.query(
        'INSERT INTO order_status_logs (order_id, operator_id, status, description) VALUES (?, ?, ?, ?)',
        [orderId, userId, 'accepted', '订单已被接单']
      );

      await conn.commit();
      res.json({ message: '接单成功' });
    } catch (err) {
      await conn.rollback();
      throw err;
    } finally {
      conn.release();
    }
  } catch (error) {
    next(error);
  }
});

router.post('/:id/progress', auth, [
  param('id').isInt().withMessage('订单ID必须是数字'),
  body('progress').notEmpty().withMessage('进度描述不能为空')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const orderId = parseInt(req.params.id);
    const userId = parseInt(req.user.id);
    const { progress } = req.body;

    const [orders] = await pool.query(
      'SELECT * FROM orders WHERE id = ?',
      [orderId]
    );

    if (orders.length === 0) {
      return res.status(404).json({ message: '订单不存在' });
    }

    const order = orders[0];

    if (order.runner_id !== userId && req.user.role !== 'admin') {
      return res.status(403).json({ message: '无权更新此订单进度' });
    }

    if (order.status !== 'accepted') {
      return res.status(400).json({ message: '订单状态不允许更新进度' });
    }

    await pool.query(
      'INSERT INTO order_progress_logs (order_id, operator_id, description) VALUES (?, ?, ?)',
      [orderId, userId, progress]
    );

    res.json({ message: '进度更新成功' });
  } catch (error) {
    next(error);
  }
});

router.post('/:id/complete', auth, [
  param('id').isInt().withMessage('订单ID必须是数字')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const orderId = parseInt(req.params.id);
    const userId = parseInt(req.user.id);

    const [orders] = await pool.query(
      'SELECT * FROM orders WHERE id = ?',
      [orderId]
    );

    if (orders.length === 0) {
      return res.status(404).json({ message: '订单不存在' });
    }

    const order = orders[0];

    if (order.runner_id !== userId && req.user.role !== 'admin') {
      return res.status(403).json({ message: '无权完成此订单' });
    }

    if (order.status !== 'accepted') {
      return res.status(400).json({ message: '订单状态不允许完成' });
    }

    const conn = await pool.getConnection();
    try {
      await conn.beginTransaction();

      await conn.query(
        'UPDATE orders SET status = ?, completed_at = NOW() WHERE id = ?',
        ['completed', orderId]
      );

      await conn.query(
        'INSERT INTO order_status_logs (order_id, operator_id, status, description) VALUES (?, ?, ?, ?)',
        [orderId, userId, 'completed', '订单已完成']
      );

      await conn.commit();
      res.json({ message: '订单已完成，请等待确认' });
    } catch (err) {
      await conn.rollback();
      throw err;
    } finally {
      conn.release();
    }
  } catch (error) {
    next(error);
  }
});

router.post('/:id/confirm', auth, [
  param('id').isInt().withMessage('订单ID必须是数字')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const orderId = parseInt(req.params.id);
    const userId = parseInt(req.user.id);

    const [orders] = await pool.query(
      'SELECT * FROM orders WHERE id = ?',
      [orderId]
    );

    if (orders.length === 0) {
      return res.status(404).json({ message: '订单不存在' });
    }

    const order = orders[0];

    if (order.publisher_id !== userId && req.user.role !== 'admin') {
      return res.status(403).json({ message: '无权确认此订单' });
    }

    if (order.status !== 'completed') {
      return res.status(400).json({ message: '订单状态不允许确认' });
    }

    const conn = await pool.getConnection();
    try {
      await conn.beginTransaction();

      await conn.query(
        'UPDATE orders SET status = ?, confirmed_at = NOW() WHERE id = ?',
        ['confirmed', orderId]
      );

      await conn.query(
        'INSERT INTO order_status_logs (order_id, operator_id, status, description) VALUES (?, ?, ?, ?)',
        [orderId, userId, 'confirmed', '订单已确认结算']
      );

      if (order.runner_id) {
        const [runner] = await conn.query(
          'SELECT id FROM users WHERE id = ?',
          [order.runner_id]
        );

        if (runner.length > 0) {
          await conn.query(`
            INSERT INTO transactions (user_id, order_id, type, amount, description, status)
            VALUES (?, ?, ?, ?, ?, ?)
          `, [order.runner_id, orderId, 'income', order.reward, `订单 #${orderId} 完成奖励`, 'completed']);
        }
      }

      await conn.commit();
      res.json({ message: '订单已确认，结算完成' });
    } catch (err) {
      await conn.rollback();
      throw err;
    } finally {
      conn.release();
    }
  } catch (error) {
    next(error);
  }
});

router.post('/:id/cancel', auth, [
  param('id').isInt().withMessage('订单ID必须是数字'),
  body('reason').optional().isString()
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const orderId = parseInt(req.params.id);
    const userId = parseInt(req.user.id);
    const { reason } = req.body;

    const [orders] = await pool.query(
      'SELECT * FROM orders WHERE id = ?',
      [orderId]
    );

    if (orders.length === 0) {
      return res.status(404).json({ message: '订单不存在' });
    }

    const order = orders[0];

    if (order.publisher_id !== userId && 
        order.runner_id !== userId && 
        req.user.role !== 'admin') {
      return res.status(403).json({ message: '无权取消此订单' });
    }

    if (!['published', 'accepted'].includes(order.status)) {
      return res.status(400).json({ message: '订单状态不允许取消' });
    }

    const conn = await pool.getConnection();
    try {
      await conn.beginTransaction();

      await conn.query(
        'UPDATE orders SET status = ?, cancelled_at = NOW() WHERE id = ?',
        ['cancelled', orderId]
      );

      await conn.query(
        'INSERT INTO order_status_logs (order_id, operator_id, status, description) VALUES (?, ?, ?, ?)',
        [orderId, userId, 'cancelled', reason || '订单已取消']
      );

      await conn.commit();
      res.json({ message: '订单已取消' });
    } catch (err) {
      await conn.rollback();
      throw err;
    } finally {
      conn.release();
    }
  } catch (error) {
    next(error);
  }
});

module.exports = router;
