const pool = require('../config/database');
const moment = require('moment');

const getSchedules = async (req, res) => {
  try {
    const { technician_id, date, start_date, end_date, status } = req.query;
    let sql = `
      SELECT s.*, t.name as technician_name 
      FROM schedules s 
      LEFT JOIN technicians t ON s.technician_id = t.id 
      WHERE 1=1
    `;
    const params = [];

    if (technician_id) {
      sql += ' AND s.technician_id = ?';
      params.push(technician_id);
    }

    if (date) {
      sql += ' AND s.date = ?';
      params.push(date);
    }

    if (start_date && end_date) {
      sql += ' AND s.date BETWEEN ? AND ?';
      params.push(start_date, end_date);
    }

    if (status) {
      sql += ' AND s.status = ?';
      params.push(status);
    }

    sql += ' ORDER BY s.date, s.start_time';

    const [schedules] = await pool.query(sql, params);

    const formattedSchedules = schedules.map(schedule => ({
      ...schedule,
      date: moment(schedule.date).format('YYYY-MM-DD'),
      start_time: schedule.start_time.toString().substring(0, 5),
      end_time: schedule.end_time.toString().substring(0, 5)
    }));

    res.json({
      success: true,
      data: formattedSchedules
    });

  } catch (error) {
    console.error('获取排班列表错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const createSchedule = async (req, res) => {
  try {
    const { technician_id, date, start_time, end_time, status } = req.body;

    if (!technician_id || !date || !start_time || !end_time) {
      return res.status(400).json({ 
        success: false, 
        message: '请填写必填字段' 
      });
    }

    const [technicians] = await pool.query(
      'SELECT * FROM technicians WHERE id = ? AND status = "active"',
      [technician_id]
    );

    if (technicians.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: '技师不存在或已被禁用' 
      });
    }

    const [existing] = await pool.query(
      'SELECT * FROM schedules WHERE technician_id = ? AND date = ? AND start_time = ?',
      [technician_id, date, start_time]
    );

    if (existing.length > 0) {
      return res.status(400).json({ 
        success: false, 
        message: '该时间已有排班' 
      });
    }

    const [result] = await pool.query(
      `INSERT INTO schedules (technician_id, date, start_time, end_time, status) 
       VALUES (?, ?, ?, ?, ?)`,
      [technician_id, date, start_time, end_time, status || 'available']
    );

    res.status(201).json({
      success: true,
      message: '排班创建成功',
      data: { id: result.insertId }
    });

  } catch (error) {
    console.error('创建排班错误:', error);
    if (error.code === 'ER_DUP_ENTRY') {
      return res.status(400).json({ 
        success: false, 
        message: '该时间已有排班' 
      });
    }
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const updateSchedule = async (req, res) => {
  try {
    const { id } = req.params;
    const { date, start_time, end_time, status } = req.body;

    const [schedules] = await pool.query(
      'SELECT * FROM schedules WHERE id = ?',
      [id]
    );

    if (schedules.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '排班不存在' 
      });
    }

    const schedule = schedules[0];

    if (schedule.status === 'booked') {
      return res.status(400).json({ 
        success: false, 
        message: '该排班已被预约，无法修改' 
      });
    }

    const updateFields = [];
    const updateValues = [];

    if (date !== undefined) {
      updateFields.push('date = ?');
      updateValues.push(date);
    }
    if (start_time !== undefined) {
      updateFields.push('start_time = ?');
      updateValues.push(start_time);
    }
    if (end_time !== undefined) {
      updateFields.push('end_time = ?');
      updateValues.push(end_time);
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
      `UPDATE schedules SET ${updateFields.join(', ')} WHERE id = ?`,
      updateValues
    );

    res.json({
      success: true,
      message: '排班更新成功'
    });

  } catch (error) {
    console.error('更新排班错误:', error);
    if (error.code === 'ER_DUP_ENTRY') {
      return res.status(400).json({ 
        success: false, 
        message: '该时间已有排班' 
      });
    }
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const deleteSchedule = async (req, res) => {
  try {
    const { id } = req.params;

    const [schedules] = await pool.query(
      'SELECT * FROM schedules WHERE id = ?',
      [id]
    );

    if (schedules.length === 0) {
      return res.status(404).json({ 
        success: false, 
        message: '排班不存在' 
      });
    }

    const schedule = schedules[0];

    if (schedule.status === 'booked') {
      return res.status(400).json({ 
        success: false, 
        message: '该排班已被预约，无法删除' 
      });
    }

    await pool.query('DELETE FROM schedules WHERE id = ?', [id]);

    res.json({
      success: true,
      message: '排班删除成功'
    });

  } catch (error) {
    console.error('删除排班错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

const batchCreateSchedule = async (req, res) => {
  try {
    const { technician_id, start_date, end_date, time_slots, status } = req.body;

    if (!technician_id || !start_date || !end_date || !time_slots || !Array.isArray(time_slots)) {
      return res.status(400).json({ 
        success: false, 
        message: '请填写必填字段' 
      });
    }

    const [technicians] = await pool.query(
      'SELECT * FROM technicians WHERE id = ? AND status = "active"',
      [technician_id]
    );

    if (technicians.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: '技师不存在或已被禁用' 
      });
    }

    const start = moment(start_date);
    const end = moment(end_date);
    const dates = [];

    let current = start.clone();
    while (current.isSameOrBefore(end)) {
      dates.push(current.format('YYYY-MM-DD'));
      current.add(1, 'day');
    }

    const createdSchedules = [];
    const errors = [];

    for (const date of dates) {
      for (const slot of time_slots) {
        try {
          const [result] = await pool.query(
            `INSERT INTO schedules (technician_id, date, start_time, end_time, status) 
             VALUES (?, ?, ?, ?, ?)`,
            [technician_id, date, slot.start_time, slot.end_time, status || 'available']
          );
          createdSchedules.push(result.insertId);
        } catch (error) {
          if (error.code !== 'ER_DUP_ENTRY') {
            errors.push({ date, slot: slot.start_time, error: error.message });
          }
        }
      }
    }

    res.json({
      success: true,
      message: `批量创建成功，共创建 ${createdSchedules.length} 个排班`,
      data: { 
        created: createdSchedules.length,
        errors: errors.length > 0 ? errors : undefined
      }
    });

  } catch (error) {
    console.error('批量创建排班错误:', error);
    res.status(500).json({ 
      success: false, 
      message: '服务器内部错误' 
    });
  }
};

module.exports = {
  getSchedules,
  createSchedule,
  updateSchedule,
  deleteSchedule,
  batchCreateSchedule
};
