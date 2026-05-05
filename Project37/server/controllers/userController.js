const db = require('../config/database');
const bcrypt = require('bcryptjs');

const getAllUsers = async (req, res) => {
  try {
    const { role, page = 1, pageSize = 10 } = req.query;
    const pageNum = parseInt(page) || 1;
    const sizeNum = parseInt(pageSize) || 10;
    const offset = (pageNum - 1) * sizeNum;

    let countSql = 'SELECT COUNT(*) as total FROM users WHERE 1=1';
    let sql = 'SELECT id, username, email, phone, address, role, created_at FROM users WHERE 1=1';
    const params = [];

    if (role) {
      countSql += ' AND role = ?';
      sql += ' AND role = ?';
      params.push(role);
    }

    sql += ' ORDER BY created_at DESC LIMIT ? OFFSET ?';
    const countParams = [...params];
    const queryParams = [...params, sizeNum, offset];

    const [countResult] = await db.query(countSql, countParams);
    const [users] = await db.query(sql, queryParams);

    res.json({
      success: true,
      data: {
        list: users,
        total: countResult[0].total,
        page: pageNum,
        pageSize: sizeNum
      }
    });
  } catch (error) {
    console.error('获取用户列表错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const getUserById = async (req, res) => {
  try {
    const { id } = req.params;

    const [users] = await db.execute(
      'SELECT id, username, email, phone, address, role, created_at FROM users WHERE id = ?',
      [id]
    );

    if (users.length === 0) {
      return res.status(404).json({
        success: false,
        message: '用户不存在'
      });
    }

    const [subscriptions] = await db.execute(
      `SELECT s.*, p.name as package_name 
       FROM subscriptions s 
       LEFT JOIN packages p ON s.package_id = p.id 
       WHERE s.user_id = ?
       ORDER BY s.created_at DESC`,
      [id]
    );

    const [orders] = await db.execute(
      `SELECT o.*, p.name as package_name 
       FROM orders o 
       LEFT JOIN subscriptions s ON o.subscription_id = s.id
       LEFT JOIN packages p ON s.package_id = p.id
       WHERE o.user_id = ?
       ORDER BY o.created_at DESC
       LIMIT 10`,
      [id]
    );

    res.json({
      success: true,
      data: {
        ...users[0],
        subscriptions,
        recentOrders: orders
      }
    });
  } catch (error) {
    console.error('获取用户详情错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const updateUser = async (req, res) => {
  try {
    const { id } = req.params;
    const { email, phone, address, role } = req.body;

    const [result] = await db.execute(
      'UPDATE users SET email = ?, phone = ?, address = ?, role = ? WHERE id = ?',
      [email || null, phone || null, address || null, role || 'user', id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '用户不存在'
      });
    }

    res.json({
      success: true,
      message: '用户信息更新成功'
    });
  } catch (error) {
    console.error('更新用户信息错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const resetPassword = async (req, res) => {
  try {
    const { id } = req.params;
    const { newPassword } = req.body;

    if (!newPassword || newPassword.length < 6) {
      return res.status(400).json({
        success: false,
        message: '密码不能为空且长度至少6位'
      });
    }

    const hashedPassword = await bcrypt.hash(newPassword, 10);

    const [result] = await db.execute(
      'UPDATE users SET password = ? WHERE id = ?',
      [hashedPassword, id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '用户不存在'
      });
    }

    res.json({
      success: true,
      message: '密码重置成功'
    });
  } catch (error) {
    console.error('重置密码错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

const deleteUser = async (req, res) => {
  try {
    const { id } = req.params;

    if (id === req.user.id) {
      return res.status(400).json({
        success: false,
        message: '不能删除自己的账号'
      });
    }

    const [result] = await db.execute(
      'DELETE FROM users WHERE id = ?',
      [id]
    );

    if (result.affectedRows === 0) {
      return res.status(404).json({
        success: false,
        message: '用户不存在'
      });
    }

    res.json({
      success: true,
      message: '用户删除成功'
    });
  } catch (error) {
    console.error('删除用户错误:', error);
    res.status(500).json({
      success: false,
      message: '服务器错误',
      error: error.message
    });
  }
};

module.exports = {
  getAllUsers,
  getUserById,
  updateUser,
  resetPassword,
  deleteUser
};
