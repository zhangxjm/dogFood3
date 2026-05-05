const pool = require('../config/database');

const getAllTechnicians = async (req, res) => {
  try {
    const { status } = req.query;
    let sql = 'SELECT * FROM technicians WHERE 1=1';
    const params = [];

    if (status) {
      sql += ' AND status = ?';
      params.push(status);
    }

    sql += ' ORDER BY created_at DESC';

    const [technicians] = await pool.query(sql, params);

    const techWithSkills = technicians.map(tech => ({
      ...tech,
      skills: tech.skills ? JSON.parse(tech.skills) : []
    }));

    res.json({
      success: true,
      data: techWithSkills
    });

  } catch (error) {
    console.error('获取技师列表错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getTechnicianById = async (req, res) => {
  try {
    const { id } = req.params;
    const [technicians] = await pool.query(
      'SELECT * FROM technicians WHERE id = ?',
      [id]
    );

    if (technicians.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '技师不存在' 
      });
    }

    const tech = technicians[0];
    const result = {
      ...tech,
      skills: tech.skills ? JSON.parse(tech.skills) : []
    };

    res.json({
      success: true,
      data: result
    });

  } catch (error) {
    console.error('获取技师详情错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const createTechnician = async (req, res) => {
  try {
    const { name, phone, avatar, skills } = req.body;

    if (!name) {
      return res.status(400).json({ 
        success: false, 
        message: '请填写技师姓名' 
      });
    }

    const [result] = await pool.query(
      `INSERT INTO technicians (name, phone, avatar, skills, status) 
       VALUES (?, ?, ?, ?, 'active')`,
      [name, phone || '', avatar || '', skills ? JSON.stringify(skills) : '[]']
    );

    res.status(201).json({
      success: true,
      message: '技师创建成功',
      data: { id: result.insertId }
    });

  } catch (error) {
    console.error('创建技师错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const updateTechnician = async (req, res) => {
  try {
    const { id } = req.params;
    const { name, phone, avatar, skills, status } = req.body;

    const [technicians] = await pool.query(
      'SELECT * FROM technicians WHERE id = ?',
      [id]
    );

    if (technicians.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '技师不存在' 
      });
    }

    const updateFields = [];
    const updateValues = [];

    if (name !== undefined) {
      updateFields.push('name = ?');
      updateValues.push(name);
    }
    if (phone !== undefined) {
      updateFields.push('phone = ?');
      updateValues.push(phone);
    }
    if (avatar !== undefined) {
      updateFields.push('avatar = ?');
      updateValues.push(avatar);
    }
    if (skills !== undefined) {
      updateFields.push('skills = ?');
      updateValues.push(JSON.stringify(skills));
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
      `UPDATE technicians SET ${updateFields.join(', ')} WHERE id = ?`,
      updateValues
    );

    res.json({
      success: true,
      message: '技师信息更新成功'
    });

  } catch (error) {
    console.error('更新技师错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const deleteTechnician = async (req, res) => {
  try {
    const { id } = req.params;

    const [technicians] = await pool.query(
      'SELECT * FROM technicians WHERE id = ?',
      [id]
    );

    if (technicians.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '技师不存在' 
      });
    }

    const [schedules] = await pool.query(
      'SELECT * FROM schedules WHERE technician_id = ? AND status != "off"',
      [id]
    );

    if (schedules.length > 0) {
      return res.status(400).json({ 
        success: false, 
        message: '该技师还有排班安排，无法删除' 
      });
    }

    await pool.query('DELETE FROM technicians WHERE id = ?', [id]);

    res.json({
      success: true,
      message: '技师删除成功'
    });

  } catch (error) {
    console.error('删除技师错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

module.exports = {
  getAllTechnicians,
  getTechnicianById,
  createTechnician,
  updateTechnician,
  deleteTechnician
};
