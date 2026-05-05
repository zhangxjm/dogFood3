const pool = require('../config/database');
const moment = require('moment');

const getAllRecords = async (req, res) => {
  try {
    const { member_id, technician_id, start_date, end_date, payment_method, keyword } = req.query;
    let sql = `
      SELECT cr.*, 
             m.name as member_name, m.level as member_level,
             t.name as technician_name
      FROM consumption_records cr 
      LEFT JOIN members m ON cr.member_id = m.id 
      LEFT JOIN technicians t ON cr.technician_id = t.id 
      WHERE 1=1
    `;
    const params = [];

    if (member_id) {
      sql += ' AND cr.member_id = ?';
      params.push(member_id);
    }

    if (technician_id) {
      sql += ' AND cr.technician_id = ?';
      params.push(technician_id);
    }

    if (start_date && end_date) {
      sql += ' AND DATE(cr.created_at) BETWEEN ? AND ?';
      params.push(start_date, end_date);
    }

    if (payment_method) {
      sql += ' AND cr.payment_method = ?';
      params.push(payment_method);
    }

    if (keyword) {
      sql += ' AND (cr.customer_name LIKE ? OR cr.customer_phone LIKE ?)';
      params.push(`%${keyword}%`, `%${keyword}%`);
    }

    sql += ' ORDER BY cr.created_at DESC';

    const [records] = await pool.query(sql, params);

    res.json({
      success: true,
      data: records
    });

  } catch (error) {
    console.error('获取消费记录错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getRecordById = async (req, res) => {
  try {
    const { id } = req.params;
    const [records] = await pool.query(
      `SELECT cr.*, 
              m.name as member_name, m.level as member_level, m.balance as member_balance,
              t.name as technician_name, t.phone as technician_phone
       FROM consumption_records cr 
       LEFT JOIN members m ON cr.member_id = m.id 
       LEFT JOIN technicians t ON cr.technician_id = t.id 
       WHERE cr.id = ?`,
      [id]
    );

    if (records.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '消费记录不存在' 
      });
    }

    res.json({
      success: true,
      data: records[0]
    });

  } catch (error) {
    console.error('获取消费记录详情错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const createRecord = async (req, res) => {
  try {
    const { 
      appointment_id, 
      member_id, 
      customer_name, 
      customer_phone, 
      service_id, 
      technician_id, 
      service_name, 
      price, 
      discount, 
      actual_amount, 
      payment_method,
      notes 
    } = req.body;

    if (!customer_name || !customer_phone || !service_id || !technician_id || !service_name || !price || !actual_amount || !payment_method) {
      return res.status(400).json({ 
        success: false, 
        message: '请填写必填字段' 
      });
    }

    let pointsEarned = 0;
    const discountAmount = discount || 0;
    const actualAmount = actual_amount || price;

    if (member_id) {
      pointsEarned = Math.floor(actualAmount);
    }

    const connection = await pool.getConnection();
    try {
      await connection.beginTransaction();

      const [result] = await connection.query(
        `INSERT INTO consumption_records (
          appointment_id, member_id, customer_name, customer_phone, service_id, technician_id,
          service_name, price, discount, actual_amount, payment_method, points_earned, notes
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
        [
          appointment_id || null, 
          member_id || null, 
          customer_name, 
          customer_phone, 
          service_id, 
          technician_id,
          service_name, 
          price, 
          discountAmount, 
          actualAmount, 
          payment_method, 
          pointsEarned,
          notes || ''
        ]
      );

      if (member_id) {
        if (pointsEarned > 0) {
          await connection.query(
            'UPDATE members SET points = points + ? WHERE id = ?',
            [pointsEarned, member_id]
          );
        }

        if (payment_method === 'balance') {
          await connection.query(
            'UPDATE members SET balance = balance - ? WHERE id = ?',
            [actualAmount, member_id]
          );
        }
      }

      if (appointment_id) {
        await connection.query(
          'UPDATE appointments SET status = "completed" WHERE id = ?',
          [appointment_id]
        );
      }

      await connection.commit();

      res.status(201).json({
        success: true,
        message: '消费记录创建成功',
        data: { 
          id: result.insertId,
          points_earned: pointsEarned
        }
      });

    } catch (error) {
      await connection.rollback();
      throw error;
    } finally {
      connection.release();
    }

  } catch (error) {
    console.error('创建消费记录错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getMemberRecords = async (req, res) => {
  try {
    const { member_id } = req.params;
    const { start_date, end_date } = req.query;

    let sql = `
      SELECT cr.*, 
             t.name as technician_name
      FROM consumption_records cr 
      LEFT JOIN technicians t ON cr.technician_id = t.id 
      WHERE cr.member_id = ?
    `;
    const params = [member_id];

    if (start_date && end_date) {
      sql += ' AND DATE(cr.created_at) BETWEEN ? AND ?';
      params.push(start_date, end_date);
    }

    sql += ' ORDER BY cr.created_at DESC';

    const [records] = await pool.query(sql, params);

    const [stats] = await pool.query(
      `SELECT 
        COUNT(*) as total_count,
        SUM(actual_amount) as total_amount,
        SUM(points_earned) as total_points
       FROM consumption_records 
       WHERE member_id = ?`,
      [member_id]
    );

    res.json({
      success: true,
      data: {
        records,
        summary: {
          total_count: stats[0].total_count || 0,
          total_amount: parseFloat(stats[0].total_amount) || 0,
          total_points: stats[0].total_points || 0
        }
      }
    });

  } catch (error) {
    console.error('获取会员消费记录错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

module.exports = {
  getAllRecords,
  getRecordById,
  createRecord,
  getMemberRecords
};
