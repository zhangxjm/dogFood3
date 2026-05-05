const pool = require('../config/database');
const bcrypt = require('bcryptjs');

const getAllMembers = async (req, res) => {
  try {
    const { level, status, keyword } = req.query;
    let sql = 'SELECT * FROM members WHERE 1=1';
    const params = [];

    if (level) {
      sql += ' AND level = ?';
      params.push(level);
    }

    if (status) {
      sql += ' AND status = ?';
      params.push(status);
    }

    if (keyword) {
      sql += ' AND (name LIKE ? OR phone LIKE ?)';
      params.push(`%${keyword}%`, `%${keyword}%`);
    }

    sql += ' ORDER BY created_at DESC';

    const [members] = await pool.query(sql, params);

    res.json({
      success: true,
      data: members
    });

  } catch (error) {
    console.error('获取会员列表错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getMemberById = async (req, res) => {
  try {
    const { id } = req.params;
    const [members] = await pool.query(
      'SELECT * FROM members WHERE id = ?',
      [id]
    );

    if (members.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '会员不存在' 
      });
    }

    res.json({
      success: true,
      data: members[0]
    });

  } catch (error) {
    console.error('获取会员详情错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getMemberByPhone = async (req, res) => {
  try {
    const { phone } = req.params;
    const [members] = await pool.query(
      'SELECT * FROM members WHERE phone = ?',
      [phone]
    );

    if (members.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '会员不存在' 
      });
    }

    res.json({
      success: true,
      data: members[0]
    });

  } catch (error) {
    console.error('根据手机号获取会员错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const createMember = async (req, res) => {
  try {
    const { name, phone, email, avatar, level, balance } = req.body;

    if (!name || !phone) {
      return res.status(400).json({ 
        success: false, 
        message: '请填写姓名和手机号' 
      });
    }

    const [existing] = await pool.query(
      'SELECT * FROM members WHERE phone = ?',
      [phone]
    );

    if (existing.length > 0) {
      return res.status(400).json({ 
        success: false, 
        message: '该手机号已存在会员' 
      });
    }

    const [result] = await pool.query(
      `INSERT INTO members (name, phone, email, avatar, level, balance, points, status) 
       VALUES (?, ?, ?, ?, ?, ?, 0, 'active')`,
      [name, phone, email || '', avatar || '', level || '普通会员', balance || 0]
    );

    res.status(201).json({
      success: true,
      message: '会员创建成功',
      data: { id: result.insertId }
    });

  } catch (error) {
    console.error('创建会员错误:', error);
    if (error.code === 'ER_DUP_ENTRY') {
      return res.status(400).json({ 
        success: false, 
        message: '该手机号已存在会员' 
      });
    }
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const updateMember = async (req, res) => {
  try {
    const { id } = req.params;
    const { name, phone, email, avatar, level, balance, points, status } = req.body;

    const [members] = await pool.query(
      'SELECT * FROM members WHERE id = ?',
      [id]
    );

    if (members.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '会员不存在' 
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
    if (email !== undefined) {
      updateFields.push('email = ?');
      updateValues.push(email);
    }
    if (avatar !== undefined) {
      updateFields.push('avatar = ?');
      updateValues.push(avatar);
    }
    if (level !== undefined) {
      updateFields.push('level = ?');
      updateValues.push(level);
    }
    if (balance !== undefined) {
      updateFields.push('balance = ?');
      updateValues.push(balance);
    }
    if (points !== undefined) {
      updateFields.push('points = ?');
      updateValues.push(points);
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
      `UPDATE members SET ${updateFields.join(', ')} WHERE id = ?`,
      updateValues
    );

    res.json({
      success: true,
      message: '会员信息更新成功'
    });

  } catch (error) {
    console.error('更新会员错误:', error);
    if (error.code === 'ER_DUP_ENTRY') {
      return res.status(400).json({ 
        success: false, 
        message: '该手机号已存在其他会员' 
      });
    }
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const rechargeBalance = async (req, res) => {
  try {
    const { id } = req.params;
    const { amount } = req.body;

    if (!amount || amount <= 0) {
      return res.status(400).json({ 
        success: false, 
        message: '充值金额必须大于0' 
      });
    }

    const [members] = await pool.query(
      'SELECT * FROM members WHERE id = ?',
      [id]
    );

    if (members.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '会员不存在' 
      });
    }

    await pool.query(
      'UPDATE members SET balance = balance + ? WHERE id = ?',
      [amount, id]
    );

    const [updated] = await pool.query(
      'SELECT * FROM members WHERE id = ?',
      [id]
    );

    res.json({
      success: true,
      message: '充值成功',
      data: { 
        id: updated[0].id,
        new_balance: updated[0].balance 
      }
    });

  } catch (error) {
    console.error('充值错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const updatePoints = async (req, res) => {
  try {
    const { id } = req.params;
    const { points, action } = req.body;

    if (points === undefined || points < 0) {
      return res.status(400).json({ 
        success: false, 
        message: '积分必须大于等于0' 
      });
    }

    const [members] = await pool.query(
      'SELECT * FROM members WHERE id = ?',
      [id]
    );

    if (members.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '会员不存在' 
      });
    }

    if (action === 'deduct') {
      if (members[0].points < points) {
        return res.status(400).json({ 
          success: false, 
          message: '积分不足' 
        });
      }
      await pool.query(
        'UPDATE members SET points = points - ? WHERE id = ?',
        [points, id]
      );
    } else {
      await pool.query(
        'UPDATE members SET points = points + ? WHERE id = ?',
        [points, id]
      );
    }

    const [updated] = await pool.query(
      'SELECT * FROM members WHERE id = ?',
      [id]
    );

    res.json({
      success: true,
      message: '积分更新成功',
      data: { 
        id: updated[0].id,
        new_points: updated[0].points 
      }
    });

  } catch (error) {
    console.error('更新积分错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const deleteMember = async (req, res) => {
  try {
    const { id } = req.params;

    const [members] = await pool.query(
      'SELECT * FROM members WHERE id = ?',
      [id]
    );

    if (members.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '会员不存在' 
      });
    }

    await pool.query('DELETE FROM members WHERE id = ?', [id]);

    res.json({
      success: true,
      message: '会员删除成功'
    });

  } catch (error) {
    console.error('删除会员错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

module.exports = {
  getAllMembers,
  getMemberById,
  getMemberByPhone,
  createMember,
  updateMember,
  rechargeBalance,
  updatePoints,
  deleteMember
};
