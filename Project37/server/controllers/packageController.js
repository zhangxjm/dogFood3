const db = require('../config/database');

const getAllPackages = async (req, res) => {
  try {
    const { status } = req.query;
    let sql = 'SELECT * FROM packages WHERE 1=1';
    const params = [];

    if (status) {
      sql += ' AND status = ?';
      params.push(status);
    }

    sql += ' ORDER BY created_at DESC';

    const [packages] = await db.execute(sql, params);

    res.json({
      success: true,
      data: packages
    });
  } catch (error) {
    console.error('获取套餐列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getPackageById = async (req, res) => {
  try {
    const { id } = req.params;

    const [packages] = await db.execute(
      'SELECT * FROM packages WHERE id = ?',
      [id]
    );

    if (packages.length === 0) {
      return res.status(404).json({
        success: false,
        message: '套餐不存在'
      });
    }

    const [packageSnacks] = await db.execute(
      `SELECT ps.*, s.name, s.description, s.price, s.image, s.category 
       FROM package_snacks ps 
       LEFT JOIN snacks s ON ps.snack_id = s.id 
       WHERE ps.package_id = ?`,
      [id]
    );

    res.json({
      success: true,
      data: {
        ...packages[0],
        snacks: packageSnacks
      }
    });
  } catch (error) {
    console.error('获取套餐详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const createPackage = async (req, res) => {
  try {
    const { name, description, price, duration, image, status } = req.body;

    if (!name || !price || !duration) {
      return res.status(400).json({
        success: false,
        message: '套餐名称、价格和时长不能为空'
      });
    }

    const [result] = await db.execute(
      'INSERT INTO packages (name, description, price, duration, image, status) VALUES (?, ?, ?, ?, ?, ?)',
      [name, description || null, price, duration, image || null, status || 'active']
    );

    res.status(201).json({
      success: true,
      message: '套餐创建成功',
      data: {
        id: result.insertId,
        name,
        price,
        duration
      }
    });
  } catch (error) {
    console.error('创建套餐错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const updatePackage = async (req, res) => {
  try {
    const { id } = req.params;
    const { name, description, price, duration, image, status } = req.body;

    const [result] = await db.execute(
      'UPDATE packages SET name = ?, description = ?, price = ?, duration = ?, image = ?, status = ? WHERE id = ?',
      [name, description || null, price, duration, image || null, status || 'active', id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '套餐不存在'
      });
    }

    res.json({
      success: true,
      message: '套餐更新成功'
    });
  } catch (error) {
    console.error('更新套餐错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const deletePackage = async (req, res) => {
  try {
    const { id } = req.params;

    const [result] = await db.execute(
      'DELETE FROM packages WHERE id = ?',
      [id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '套餐不存在'
      });
    }

    res.json({
      success: true,
      message: '套餐删除成功'
    });
  } catch (error) {
    console.error('删除套餐错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

module.exports = {
  getAllPackages,
  getPackageById,
  createPackage,
  updatePackage,
  deletePackage
};
