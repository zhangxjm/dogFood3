const express = require('express');
const { body, param, query, validationResult } = require('express-validator');
const pool = require('../config/database');
const { auth, authorize } = require('../middleware/auth');

const router = express.Router();

router.get('/', auth, [
  query('order_id').optional().isInt(),
  query('reviewee_id').optional().isInt(),
  query('page').optional().isInt({ min: 1 }),
  query('limit').optional().isInt({ min: 1, max: 100 })
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { order_id, reviewee_id, page = 1, limit = 10 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = parseInt(limit);
    const offsetNum = (pageNum - 1) * limitNum;

    let conditions = [];
    let params = [];

    if (order_id) {
      conditions.push('r.order_id = ?');
      params.push(parseInt(order_id));
    }

    if (reviewee_id) {
      conditions.push('r.reviewee_id = ?');
      params.push(parseInt(reviewee_id));
    }

    const whereClause = conditions.length > 0 ? 'WHERE ' + conditions.join(' AND ') : '';

    const countSql = `SELECT COUNT(*) as total FROM reviews r ${whereClause}`;
    const [countResult] = await pool.query(countSql, params);
    const total = countResult[0]?.total || 0;

    const selectSql = `
      SELECT r.*, 
             u_reviewer.username as reviewer_name,
             u_reviewee.username as reviewee_name,
             o.title as order_title
      FROM reviews r
      LEFT JOIN users u_reviewer ON r.reviewer_id = u_reviewer.id
      LEFT JOIN users u_reviewee ON r.reviewee_id = u_reviewee.id
      LEFT JOIN orders o ON r.order_id = o.id
      ${whereClause}
      ORDER BY r.created_at DESC 
      LIMIT ${limitNum} OFFSET ${offsetNum}
    `;
    
    const [reviews] = await pool.query(selectSql, params);

    res.json({
      reviews,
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

router.get('/user/:userId', [
  param('userId').isInt().withMessage('用户ID必须是数字')
], async (req, res, next) => {
  try {
    const userId = parseInt(req.params.userId);

    const [stats] = await pool.query(`
      SELECT 
        COUNT(*) as total_reviews,
        AVG(rating) as average_rating,
        SUM(CASE WHEN rating = 5 THEN 1 ELSE 0 END) as five_star,
        SUM(CASE WHEN rating = 4 THEN 1 ELSE 0 END) as four_star,
        SUM(CASE WHEN rating = 3 THEN 1 ELSE 0 END) as three_star,
        SUM(CASE WHEN rating = 2 THEN 1 ELSE 0 END) as two_star,
        SUM(CASE WHEN rating = 1 THEN 1 ELSE 0 END) as one_star
      FROM reviews 
      WHERE reviewee_id = ?
    `, [userId]);

    const [reviews] = await pool.query(`
      SELECT r.*, 
             u_reviewer.username as reviewer_name,
             o.title as order_title
      FROM reviews r
      LEFT JOIN users u_reviewer ON r.reviewer_id = u_reviewer.id
      LEFT JOIN orders o ON r.order_id = o.id
      WHERE r.reviewee_id = ?
      ORDER BY r.created_at DESC
      LIMIT 20
    `, [userId]);

    res.json({
      stats: stats[0] || {},
      recentReviews: reviews
    });
  } catch (error) {
    next(error);
  }
});

router.post('/', auth, [
  body('order_id').isInt().withMessage('订单ID必须是数字'),
  body('rating').isInt({ min: 1, max: 5 }).withMessage('评分必须在1-5之间'),
  body('comment').optional().isString().isLength({ max: 500 }).withMessage('评价内容不能超过500字符')
], async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { order_id, rating, comment } = req.body;
    const orderId = parseInt(order_id);
    const ratingNum = parseInt(rating);
    const userId = parseInt(req.user.id);

    const [orders] = await pool.query(
      'SELECT * FROM orders WHERE id = ?',
      [orderId]
    );

    if (orders.length === 0) {
      return res.status(404).json({ message: '订单不存在' });
    }

    const order = orders[0];

    if (order.status !== 'confirmed') {
      return res.status(400).json({ message: '只有已确认结算的订单才能评价' });
    }

    let revieweeId = null;
    let reviewType = null;

    if (order.publisher_id === userId && order.runner_id) {
      revieweeId = order.runner_id;
      reviewType = 'to_runner';
    } else if (order.runner_id === userId) {
      revieweeId = order.publisher_id;
      reviewType = 'to_publisher';
    } else {
      return res.status(403).json({ message: '无权评价此订单' });
    }

    const [existingReviews] = await pool.query(
      'SELECT id FROM reviews WHERE order_id = ? AND reviewer_id = ?',
      [orderId, userId]
    );

    if (existingReviews.length > 0) {
      return res.status(400).json({ message: '您已经评价过此订单' });
    }

    const [result] = await pool.query(`
      INSERT INTO reviews (order_id, reviewer_id, reviewee_id, rating, comment, review_type)
      VALUES (?, ?, ?, ?, ?, ?)
    `, [orderId, userId, revieweeId, ratingNum, comment || null, reviewType]);

    const [avgRating] = await pool.query(`
      SELECT AVG(rating) as avg_rating, COUNT(*) as review_count
      FROM reviews
      WHERE reviewee_id = ?
    `, [revieweeId]);

    await pool.query(`
      UPDATE users SET 
        average_rating = ?, 
        review_count = ?
      WHERE id = ?
    `, [avgRating[0]?.avg_rating || 0, avgRating[0]?.review_count || 0, revieweeId]);

    res.status(201).json({
      message: '评价成功',
      reviewId: result.insertId
    });
  } catch (error) {
    next(error);
  }
});

module.exports = router;
