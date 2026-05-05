const express = require('express');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const router = express.Router();

router.get('/', authenticateToken, async (req, res) => {
  try {
    const [rows] = await pool.execute('SELECT * FROM studios ORDER BY created_at DESC');
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取画室列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;
    const [rows] = await pool.execute('SELECT * FROM studios WHERE id = ?', [id]);
    
    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: '画室不存在'
      });
    }

    res.json({
      success: true,
      data: rows[0]
    });
  } catch (error) {
    console.error('获取画室详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.post('/', authenticateToken, [
  body('name').notEmpty().withMessage('画室名称不能为空'),
  body('address').notEmpty().withMessage('地址不能为空'),
  body('phone').notEmpty().withMessage('联系电话不能为空')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    const { name, address, phone, description } = req.body;

    const [result] = await pool.execute(
      'INSERT INTO studios (name, address, phone, description) VALUES (?, ?, ?, ?)',
      [name, address, phone, description]
    );

    res.status(201).json({
      success: true,
      message: '画室创建成功',
      data: { id: result.insertId }
    });
  } catch (error) {
    console.error('创建画室错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id', authenticateToken, [
  body('name').notEmpty().withMessage('画室名称不能为空'),
  body('address').notEmpty().withMessage('地址不能为空'),
  body('phone').notEmpty().withMessage('联系电话不能为空')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    const { id } = req.params;
    const { name, address, phone, description } = req.body;

    const [result] = await pool.execute(
      'UPDATE studios SET name = ?, address = ?, phone = ?, description = ? WHERE id = ?',
      [name, address, phone, description, id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '画室不存在'
      });
    }

    res.json({
      success: true,
      message: '画室更新成功'
    });
  } catch (error) {
    console.error('更新画室错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.delete('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [courses] = await pool.execute('SELECT id FROM courses WHERE studio_id = ?', [id]);
    if (courses.length > 0) {
      return res.status(400).json({
        success: false,
        message: '该画室下还有课程，无法删除'
      });
    }

    const [result] = await pool.execute('DELETE FROM studios WHERE id = ?', [id]);

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '画室不存在'
      });
    }

    res.json({
      success: true,
      message: '画室删除成功'
    });
  } catch (error) {
    console.error('删除画室错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
