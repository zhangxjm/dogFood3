const db = require('../config/database');

const getAllSnacks = async (req, res) => {
  try {
    const { category, status, page = 1, pageSize = 10 } = req.query;
    const pageNum = parseInt(page) || 1;
    const sizeNum = parseInt(pageSize) || 10;
    const offset = (pageNum - 1) * sizeNum;

    let countSql = 'SELECT COUNT(*) as total FROM snacks WHERE 1=1';
    let sql = 'SELECT * FROM snacks WHERE 1=1';
    const params = [];

    if (category) {
      countSql += ' AND category = ?';
      sql += ' AND category = ?';
      params.push(category);
    }

    if (status) {
      countSql += ' AND status = ?';
      sql += ' AND status = ?';
      params.push(status);
    }

    sql += ' ORDER BY created_at DESC LIMIT ? OFFSET ?';
    const countParams = [...params];
    const queryParams = [...params, sizeNum, offset];

    const [countResult] = await db.query(countSql, countParams);
    const [snacks] = await db.query(sql, queryParams);

    res.json({
      success: true,
      data: {
        list: snacks,
        total: countResult[0].total,
        page: pageNum,
        pageSize: sizeNum
      }
    });
  } catch (error) {
    console.error('获取零食列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getSnackById = async (req, res) => {
  try {
    const { id } = req.params;

    const [snacks] = await db.execute(
      'SELECT * FROM snacks WHERE id = ?',
      [id]
    );

    if (snacks.length === 0) {
      return res.status(404).json({
        success: false,
        message: '零食不存在'
      });
    }

    res.json({
      success: true,
      data: snacks[0]
    });
  } catch (error) {
    console.error('获取零食详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const createSnack = async (req, res) => {
  try {
    const { name, description, price, stock, image, category, status } = req.body;

    if (!name || !price) {
      return res.status(400).json({
        success: false,
        message: '零食名称和价格不能为空'
      });
    }

    const [result] = await db.execute(
      `INSERT INTO snacks (name, description, price, stock, image, category, status)
       VALUES (?, ?, ?, ?, ?, ?, ?)`,
      [name, description || null, price, stock || 0, image || null, category || null, status || 'active']
    );

    res.status(201).json({
      success: true,
      message: '零食创建成功',
      data: {
        id: result.insertId,
        name,
        price
      }
    });
  } catch (error) {
    console.error('创建零食错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const updateSnack = async (req, res) => {
  try {
    const { id } = req.params;
    const { name, description, price, stock, image, category, status } = req.body;

    const [result] = await db.execute(
      `UPDATE snacks 
       SET name = ?, description = ?, price = ?, stock = ?, 
           image = ?, category = ?, status = ?
       WHERE id = ?`,
      [name, description || null, price, stock || 0, image || null, 
       category || null, status || 'active', id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '零食不存在'
      });
    }

    res.json({
      success: true,
      message: '零食更新成功'
    });
  } catch (error) {
    console.error('更新零食错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const deleteSnack = async (req, res) => {
  try {
    const { id } = req.params;

    const [result] = await db.execute(
      'DELETE FROM snacks WHERE id = ?',
      [id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '零食不存在'
      });
    }

    res.json({
      success: true,
      message: '零食删除成功'
    });
  } catch (error) {
    console.error('删除零食错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getCategories = async (req, res) => {
  try {
    const [categories] = await db.execute(
      'SELECT DISTINCT category FROM snacks WHERE category IS NOT NULL AND category != "" ORDER BY category'
    );

    res.json({
      success: true,
      data: categories.map(c => c.category)
    });
  } catch (error) {
    console.error('获取分类列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

module.exports = {
  getAllSnacks,
  getSnackById,
  createSnack,
  updateSnack,
  deleteSnack,
  getCategories
};
