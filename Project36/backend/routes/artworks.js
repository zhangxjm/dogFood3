const express = require('express');
const { body, validationResult } = require('express-validator');
const pool = require('../config/database');
const { authenticateToken } = require('../middleware/auth');
const upload = require('../config/upload');
const router = express.Router();

router.get('/', authenticateToken, async (req, res) => {
  try {
    const { student_id, teacher_id } = req.query;
    let sql = `
      SELECT a.*, s.name as student_name, t.name as teacher_name
      FROM artworks a
      LEFT JOIN students s ON a.student_id = s.id
      LEFT JOIN teachers t ON a.teacher_id = t.id
      WHERE 1=1
    `;
    const params = [];

    if (student_id) {
      sql += ' AND a.student_id = ?';
      params.push(student_id);
    }
    if (teacher_id) {
      sql += ' AND a.teacher_id = ?';
      params.push(teacher_id);
    }
    sql += ' ORDER BY a.created_at DESC';

    const [rows] = await pool.execute(sql, params);
    res.json({
      success: true,
      data: rows
    });
  } catch (error) {
    console.error('获取作品列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.get('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;
    const [rows] = await pool.execute(`
      SELECT a.*, s.name as student_name, t.name as teacher_name
      FROM artworks a
      LEFT JOIN students s ON a.student_id = s.id
      LEFT JOIN teachers t ON a.teacher_id = t.id
      WHERE a.id = ?
    `, [id]);
    
    if (rows.length === 0) {
      return res.status(404).json({
        success: false,
        message: '作品不存在'
      });
    }

    res.json({
      success: true,
      data: rows[0]
    });
  } catch (error) {
    console.error('获取作品详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.post('/', authenticateToken, upload.single('image'), [
  body('student_id').notEmpty().withMessage('学员ID不能为空'),
  body('title').notEmpty().withMessage('作品标题不能为空')
], async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: errors.array()[0].msg
      });
    }

    if (!req.file) {
      return res.status(400).json({
        success: false,
        message: '请上传作品图片'
      });
    }

    const { student_id, title, description, teacher_id, score, feedback } = req.body;
    const image_url = `/uploads/${req.file.filename}`;

    const [students] = await pool.execute('SELECT * FROM students WHERE id = ?', [student_id]);
    if (students.length === 0) {
      return res.status(400).json({
        success: false,
        message: '学员不存在'
      });
    }

    const [result] = await pool.execute(
      `INSERT INTO artworks (student_id, title, description, image_url, teacher_id, score, feedback) 
       VALUES (?, ?, ?, ?, ?, ?, ?)`,
      [student_id, title, description, image_url, teacher_id, score, feedback]
    );

    res.status(201).json({
      success: true,
      message: '作品上传成功',
      data: { 
        id: result.insertId,
        image_url: image_url
      }
    });
  } catch (error) {
    console.error('上传作品错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.put('/:id', authenticateToken, upload.single('image'), [
  body('title').notEmpty().withMessage('作品标题不能为空')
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
    const { title, description, teacher_id, score, feedback } = req.body;

    const [artworks] = await pool.execute('SELECT * FROM artworks WHERE id = ?', [id]);
    if (artworks.length === 0) {
      return res.status(404).json({
        success: false,
        message: '作品不存在'
      });
    }

    let image_url = artworks[0].image_url;
    if (req.file) {
      image_url = `/uploads/${req.file.filename}`;
    }

    await pool.execute(
      `UPDATE artworks SET title = ?, description = ?, image_url = ?, teacher_id = ?, score = ?, feedback = ? WHERE id = ?`,
      [title, description, image_url, teacher_id, score, feedback, id]
    );

    res.json({
      success: true,
      message: '作品更新成功',
      data: { image_url: image_url }
    });
  } catch (error) {
    console.error('更新作品错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

router.delete('/:id', authenticateToken, async (req, res) => {
  try {
    const { id } = req.params;

    const [result] = await pool.execute('DELETE FROM artworks WHERE id = ?', [id]);

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '作品不存在'
      });
    }

    res.json({
      success: true,
      message: '作品删除成功'
    });
  } catch (error) {
    console.error('删除作品错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器内部错误'
    });
  }
});

module.exports = router;
