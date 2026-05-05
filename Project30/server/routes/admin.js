const express = require('express');
const { body, param, query, validationResult } = require('express-validator');
const pool = require('../config/database');
const { auth, authorize } = require('../middleware/auth');

const router = express.Router();

router.get('/dashboard', auth, authorize('admin'), async (req, res, next) => {
  try {
    const [userStats] = await pool.query(`
      SELECT 
        COUNT(*) as total_users,
        SUM(CASE WHEN role = 'user' THEN 1 ELSE 0 END) as regular_users,
        SUM(CASE WHEN role = 'runner' THEN 1 ELSE 0 END) as runners,
        SUM(CASE WHEN role = 'admin' THEN 1 ELSE 0 END) as admins,
        SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as active_users,
        SUM(CASE WHEN status = 'banned' THEN 1 ELSE 0 END) as banned_users
      FROM users
    `);

    const [orderStats] = await pool.query(`
      SELECT 
        COUNT(*) as total_orders,
        SUM(CASE WHEN status = 'published' THEN 1 ELSE 0 END) as published_orders,
        SUM(CASE WHEN status = 'accepted' THEN 1 ELSE 0 END) as accepted_orders,
        SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed_orders,
        SUM(CASE WHEN status = 'confirmed' THEN 1 ELSE 0 END) as confirmed_orders,
        SUM(CASE WHEN status = 'cancelled' THEN 1 ELSE 0 END) as cancelled_orders,
        SUM(reward) as total_reward
      FROM orders
    `);

    const [reviewStats] = await pool.query(`
      SELECT 
        COUNT(*) as total_reviews,
        AVG(rating) as average_rating
      FROM reviews
    `);

    const [recentOrders] = await pool.query(`
      SELECT o.*, u.username as publisher_name
      FROM orders o
      LEFT JOIN users u ON o.publisher_id = u.id
      ORDER BY o.created_at DESC
      LIMIT 10
    `);

    const [recentUsers] = await pool.query(`
      SELECT id, username, email, role, status, created_at
      FROM users
      ORDER BY created_at DESC
      LIMIT 10
    `);

    res.json({
      userStats: userStats[0] || {},
      orderStats: orderStats[0] || {},
      reviewStats: reviewStats[0] || {},
      recentOrders,
      recentUsers
    });
  } catch (error) {
    next(error);
  }
});

router.get('/users', auth, authorize('admin'), [
  query('role').optional().isString(),
  query('status').optional().isString(),
  query('page').optional().isInt({ min: 1 }),
  query('limit').optional().isInt({ min: 1, max: 100 })
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { role, status, page = 1, limit = 10 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = parseInt(limit);
    const offsetNum = (pageNum - 1) * limitNum;

    let conditions = [];
    let params = [];

    if (role) {
      conditions.push('role = ?');
      params.push(role);
    }

    if (status) {
      conditions.push('status = ?');
      params.push(status);
    }

    const whereClause = conditions.length > 0 ? 'WHERE ' + conditions.join(' AND ') : '';

    const countSql = `SELECT COUNT(*) as total FROM users ${whereClause}`;
    const [countResult] = await pool.query(countSql, params);
    const total = countResult[0]?.total || 0;

    const selectSql = `
      SELECT id, username, email, phone, real_name, student_id, 
             role, status, average_rating, review_count, created_at
      FROM users 
      ${whereClause}
      ORDER BY created_at DESC 
      LIMIT ${limitNum} OFFSET ${offsetNum}
    `;
    
    const [users] = await pool.query(selectSql, params);

    res.json({
      users,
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

router.put('/users/:id/status', auth, authorize('admin'), [
  param('id').isInt().withMessage('用户ID必须是数字'),
  body('status').isIn(['active', 'banned', 'pending']).withMessage('无效的状态值')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const userId = parseInt(req.params.id);
    const { status } = req.body;

    const [users] = await pool.query(
      'SELECT id, role FROM users WHERE id = ?',
      [userId]
    );

    if (users.length === 0) {
      return res.status(404).json({ message: '用户不存在' });
    }

    if (users[0].role === 'admin') {
      return res.status(400).json({ message: '不能修改管理员状态' });
    }

    await pool.query(
      'UPDATE users SET status = ? WHERE id = ?',
      [status, userId]
    );

    res.json({ message: `用户状态已更新为 ${status}` });
  } catch (error) {
    next(error);
  }
});

router.put('/users/:id/role', auth, authorize('admin'), [
  param('id').isInt().withMessage('用户ID必须是数字'),
  body('role').isIn(['user', 'runner', 'admin']).withMessage('无效的角色值')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const userId = parseInt(req.params.id);
    const { role } = req.body;

    const [users] = await pool.query(
      'SELECT id FROM users WHERE id = ?',
      [userId]
    );

    if (users.length === 0) {
      return res.status(404).json({ message: '用户不存在' });
    }

    await pool.query(
      'UPDATE users SET role = ? WHERE id = ?',
      [role, userId]
    );

    res.json({ message: `用户角色已更新为 ${role}` });
  } catch (error) {
    next(error);
  }
});

router.get('/categories', auth, authorize('admin'), async (req, res, next) => {
  try {
    const [categories] = await pool.query(`
      SELECT c.*, COUNT(o.id) as order_count
      FROM categories c
      LEFT JOIN orders o ON c.id = o.category_id
      GROUP BY c.id
      ORDER BY c.sort_order ASC
    `);

    res.json({ categories });
  } catch (error) {
    next(error);
  }
});

router.post('/categories', auth, authorize('admin'), [
  body('name').notEmpty().withMessage('分类名称不能为空'),
  body('sort_order').optional().isInt()
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { name, description, sort_order = 0 } = req.body;

    const [existing] = await pool.query(
      'SELECT id FROM categories WHERE name = ?',
      [name]
    );

    if (existing.length > 0) {
      return res.status(400).json({ message: '分类名称已存在' });
    }

    const [result] = await pool.query(
      'INSERT INTO categories (name, description, sort_order) VALUES (?, ?, ?)',
      [name, description || null, parseInt(sort_order)]
    );

    res.status(201).json({
      message: '分类创建成功',
      categoryId: result.insertId
    });
  } catch (error) {
    next(error);
  }
});

router.put('/categories/:id', auth, authorize('admin'), [
  param('id').isInt().withMessage('分类ID必须是数字'),
  body('name').notEmpty().withMessage('分类名称不能为空')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const categoryId = parseInt(req.params.id);
    const { name, description, sort_order } = req.body;

    const [categories] = await pool.query(
      'SELECT id FROM categories WHERE id = ?',
      [categoryId]
    );

    if (categories.length === 0) {
      return res.status(404).json({ message: '分类不存在' });
    }

    await pool.query(
      'UPDATE categories SET name = ?, description = ?, sort_order = ? WHERE id = ?',
      [name, description || null, sort_order || 0, categoryId]
    );

    res.json({ message: '分类更新成功' });
  } catch (error) {
    next(error);
  }
});

router.delete('/categories/:id', auth, authorize('admin'), [
  param('id').isInt().withMessage('分类ID必须是数字')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const categoryId = parseInt(req.params.id);

    const [orders] = await pool.query(
      'SELECT COUNT(*) as count FROM orders WHERE category_id = ?',
      [categoryId]
    );

    if (orders[0].count > 0) {
      return res.status(400).json({ message: '该分类下存在订单，无法删除' });
    }

    const [result] = await pool.query(
      'DELETE FROM categories WHERE id = ?',
      [categoryId]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({ message: '分类不存在' });
    }

    res.json({ message: '分类删除成功' });
  } catch (error) {
    next(error);
  }
});

router.get('/orders/audit', auth, authorize('admin'), [
  query('page').optional().isInt({ min: 1 }),
  query('limit').optional().isInt({ min: 1, max: 100 })
], async (req, res, next) => {
  try {
    const { page = 1, limit = 10 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = parseInt(limit);
    const offsetNum = (pageNum - 1) * limitNum;

    const [countResult] = await pool.query(`
      SELECT COUNT(*) as total FROM orders 
      WHERE status IN ('published', 'accepted', 'completed')
    `);
    const total = countResult[0]?.total || 0;

    const [orders] = await pool.query(`
      SELECT o.*, 
             u_publisher.username as publisher_name,
             u_runner.username as runner_name,
             c.name as category_name
      FROM orders o
      LEFT JOIN users u_publisher ON o.publisher_id = u_publisher.id
      LEFT JOIN users u_runner ON o.runner_id = u_runner.id
      LEFT JOIN categories c ON o.category_id = c.id
      WHERE o.status IN ('published', 'accepted', 'completed')
      ORDER BY o.created_at DESC
      LIMIT ${limitNum} OFFSET ${offsetNum}
    `);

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

module.exports = router;
