const express = require('express');
const pool = require('../config/database');

const router = express.Router();

router.get('/', async (req, res, next) => {
  try {
    const [categories] = await pool.execute(`
      SELECT c.*, COUNT(o.id) as order_count
      FROM categories c
      LEFT JOIN orders o ON c.id = o.category_id AND o.status = 'published'
      GROUP BY c.id
      ORDER BY c.sort_order ASC
    `);

    res.json({ categories });
  } catch (error) {
    next(error);
  }
});

module.exports = router;
