const pool = require('../config/database');
const moment = require('moment');

const getAllAppointments = async (req, res) => {
  try {
    const { status, technician_id, member_id, start_date, end_date, keyword } = req.query;
    let sql = `
      SELECT a.*, 
             s.name as service_name, s.price as service_price, s.duration as service_duration,
             t.name as technician_name,
             m.name as member_name, m.level as member_level
      FROM appointments a 
      LEFT JOIN services s ON a.service_id = s.id 
      LEFT JOIN technicians t ON a.technician_id = t.id 
      LEFT JOIN members m ON a.member_id = m.id 
      WHERE 1=1
    `;
    const params = [];

    if (status) {
      sql += ' AND a.status = ?';
      params.push(status);
    }

    if (technician_id) {
      sql += ' AND a.technician_id = ?';
      params.push(technician_id);
    }

    if (member_id) {
      sql += ' AND a.member_id = ?';
      params.push(member_id);
    }

    if (start_date && end_date) {
      sql += ' AND a.appointment_date BETWEEN ? AND ?';
      params.push(start_date, end_date);
    }

    if (keyword) {
      sql += ' AND (a.customer_name LIKE ? OR a.customer_phone LIKE ?)';
      params.push(`%${keyword}%`, `%${keyword}%`);
    }

    sql += ' ORDER BY a.appointment_date DESC, a.appointment_time DESC';

    const [appointments] = await pool.query(sql, params);

    const formattedAppointments = appointments.map(apt => ({
      ...apt,
      appointment_date: moment(apt.appointment_date).format('YYYY-MM-DD'),
      appointment_time: apt.appointment_time.toString().substring(0, 5)
    }));

    res.json({
      success: true,
      data: formattedAppointments
    });

  } catch (error) {
    console.error('获取预约列表错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const getAppointmentById = async (req, res) => {
  try {
    const { id } = req.params;
    const [appointments] = await pool.query(
      `SELECT a.*, 
              s.name as service_name, s.price as service_price, s.duration as service_duration, s.description as service_description,
              t.name as technician_name, t.phone as technician_phone,
              m.name as member_name, m.level as member_level, m.balance as member_balance, m.points as member_points
       FROM appointments a 
       LEFT JOIN services s ON a.service_id = s.id 
       LEFT JOIN technicians t ON a.technician_id = t.id 
       LEFT JOIN members m ON a.member_id = m.id 
       WHERE a.id = ?`,
      [id]
    );

    if (appointments.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '预约不存在' 
      });
    }

    const apt = appointments[0];
    const result = {
      ...apt,
      appointment_date: moment(apt.appointment_date).format('YYYY-MM-DD'),
      appointment_time: apt.appointment_time.toString().substring(0, 5)
    };

    res.json({
      success: true,
      data: result
    });

  } catch (error) {
    console.error('获取预约详情错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const createAppointment = async (req, res) => {
  try {
    const { 
      member_id, 
      customer_name, 
      customer_phone, 
      service_id, 
      technician_id, 
      schedule_id, 
      notes 
    } = req.body;

    if (!customer_name || !customer_phone || !service_id || !technician_id || !schedule_id) {
      return res.status(400).json({ 
        success: false, 
        message: '请填写必填字段' 
      });
    }

    const [services] = await pool.query(
      'SELECT * FROM services WHERE id = ? AND status = "active"',
      [service_id]
    );

    if (services.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: '服务项目不存在或已下架' 
      });
    }

    const [technicians] = await pool.query(
      'SELECT * FROM technicians WHERE id = ? AND status = "active"',
      [technician_id]
    );

    if (technicians.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: '技师不存在或已禁用' 
      });
    }

    const [schedules] = await pool.query(
      'SELECT * FROM schedules WHERE id = ? AND status = "available"',
      [schedule_id]
    );

    if (schedules.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: '该时间已被预约或不可用' 
      });
    }

    const schedule = schedules[0];

    const connection = await pool.getConnection();
    try {
      await connection.beginTransaction();

      const [result] = await connection.query(
        `INSERT INTO appointments (
          member_id, customer_name, customer_phone, service_id, technician_id, schedule_id,
          appointment_date, appointment_time, status, notes
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending', ?)`,
        [
          member_id || null, 
          customer_name, 
          customer_phone, 
          service_id, 
          technician_id, 
          schedule_id,
          schedule.date, 
          schedule.start_time, 
          notes || ''
        ]
      );

      await connection.query(
        'UPDATE schedules SET status = "booked" WHERE id = ?',
        [schedule_id]
      );

      await connection.commit();

      res.status(201).json({
        success: true,
        message: '预约创建成功',
        data: { id: result.insertId }
      });

    } catch (error) {
      await connection.rollback();
      throw error;
    } finally {
      connection.release();
    }

  } catch (error) {
    console.error('创建预约错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const updateAppointmentStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    if (!status) {
      return res.status(400).json({ 
        success: false, 
        message: '请提供状态' 
      });
    }

    const validStatuses = ['pending', 'confirmed', 'completed', 'cancelled', 'no_show'];
    if (!validStatuses.includes(status)) {
      return res.status(400).json({ 
        success: false, 
        message: '无效的状态值' 
      });
    }

    const [appointments] = await pool.query(
      'SELECT * FROM appointments WHERE id = ?',
      [id]
    );

    if (appointments.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '预约不存在' 
      });
    }

    const appointment = appointments[0];

    const connection = await pool.getConnection();
    try {
      await connection.beginTransaction();

      await connection.query(
        'UPDATE appointments SET status = ? WHERE id = ?',
        [status, id]
      );

      if (status === 'cancelled') {
        await connection.query(
          'UPDATE schedules SET status = "available" WHERE id = ?',
          [appointment.schedule_id]
        );
      }

      await connection.commit();

      res.json({
        success: true,
        message: '预约状态更新成功'
      });

    } catch (error) {
      await connection.rollback();
      throw error;
    } finally {
      connection.release();
    }

  } catch (error) {
    console.error('更新预约状态错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const cancelAppointment = async (req, res) => {
  try {
    const { id } = req.params;
    const { reason } = req.body;

    const [appointments] = await pool.query(
      'SELECT * FROM appointments WHERE id = ?',
      [id]
    );

    if (appointments.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '预约不存在' 
      });
    }

    const appointment = appointments[0];

    if (appointment.status === 'cancelled') {
      return res.status(400).json({ 
        success: false, 
        message: '该预约已取消' 
      });
    }

    if (appointment.status === 'completed') {
      return res.status(400).json({ 
        success: false, 
        message: '已完成的预约不能取消' 
      });
    }

    const connection = await pool.getConnection();
    try {
      await connection.beginTransaction();

      await connection.query(
        'UPDATE appointments SET status = "cancelled", notes = CONCAT(COALESCE(notes, ""), ?) WHERE id = ?',
        [reason ? `\n取消原因: ${reason}` : '', id]
      );

      await connection.query(
        'UPDATE schedules SET status = "available" WHERE id = ?',
        [appointment.schedule_id]
      );

      await connection.commit();

      res.json({
        success: true,
        message: '预约取消成功'
      });

    } catch (error) {
      await connection.rollback();
      throw error;
    } finally {
      connection.release();
    }

  } catch (error) {
    console.error('取消预约错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

module.exports = {
  getAllAppointments,
  getAppointmentById,
  createAppointment,
  updateAppointmentStatus,
  cancelAppointment
};
