const pool = require('../config/database');

const getAllServices = async (req, res) => {
  try {
    const { category, status } = req.query;
    let sql = 'SELECT * FROM services WHERE 1=1';
    const params = [];

    if (category) {
      sql += ' AND category = ?';
      params.push(category);
    }

    if (status) {
      sql += ' AND status = ?';
      params.push(status);
    }

    sql += ' ORDER BY created_at DESC';

    const [services] = await pool.query(sql, params);

    res.json({
      success: true,
      data: services
    });

  } catch (error) {
    console.error('获取服务列表错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getServiceById = async (req, res) => {
  try {
    const { id } = req.params;
    const [services] = await pool.query(
      'SELECT * FROM services WHERE id = ?',
      [id]
    );

    if (services.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '服务不存在' 
      });
    }

    res.json({
      success: true,
      data: services[0]
    });

  } catch (error) {
    console.error('获取服务详情错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const createService = async (req, res) => {
  try {
    const { name, category, description, price, duration } = req.body;

    if (!name || !category || !price || !duration) {
      return res.status(400).json({ 
        success: false, 
        message: '请填写必填字段' 
      });
    }

    const [result] = await pool.query(
      `INSERT INTO services (name, category, description, price, duration, status) 
       VALUES (?, ?, ?, ?, ?, 'active')`,
      [name, category, description || '', price, duration]
    );

    res.status(201).json({
      success: true,
      message: '服务创建成功',
      data: { id: result.insertId }
    });

  } catch (error) {
    console.error('创建服务错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const updateService = async (req, res) => {
  try {
    const { id } = req.params;
    const { name, category, description, price, duration, status } = req.body;

    const [services] = await pool.query(
      'SELECT * FROM services WHERE id = ?',
      [id]
    );

    if (services.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '服务不存在' 
      });
    }

    const updateFields = [];
    const updateValues = [];

    if (name !== undefined) {
      updateFields.push('name = ?');
      updateValues.push(name);
    }
    if (category !== undefined) {
      updateFields.push('category = ?');
      updateValues.push(category);
    }
    if (description !== undefined) {
      updateFields.push('description = ?');
      updateValues.push(description);
    }
    if (price !== undefined) {
      updateFields.push('price = ?');
      updateValues.push(price);
    }
    if (duration !== undefined) {
      updateFields.push('duration = ?');
      updateValues.push(duration);
    }
    if (status !== undefined) {
      updateFields.push('status = ?');
      updateValues.push(status);
    }

    if (updateFields.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: '没有要更新的字段' 
      });
    }

    updateValues.push(id);

    await pool.query(
      `UPDATE services SET ${updateFields.join(', ')} WHERE id = ?`,
      updateValues
    );

    res.json({
      success: true,
      message: '服务更新成功'
    });

  } catch (error) {
    console.error('更新服务错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const deleteService = async (req, res) => {
  try {
    const { id } = req.params;

    const [services] = await pool.query(
      'SELECT * FROM services WHERE id = ?',
      [id]
    );

    if (services.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '服务不存在' 
      });
    }

    await pool.query('DELETE FROM services WHERE id = ?', [id]);

    res.json({
      success: true,
      message: '服务删除成功'
    });

  } catch (error) {
    console.error('删除服务错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

module.exports = {
  getAllServices,
  getServiceById,
  createService,
  updateService,
  deleteService
};
