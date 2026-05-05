const { Op } = require('sequelize');
const { Room } = require('../models');

exports.getAllRooms = async (req, res) => {
  try {
    const { status, type, keyword } = req.query;
    
    const where = {};
    if (status) {
      where.status = status;
    }
    if (type) {
      where.type = type;
    }
    if (keyword) {
      where[Op.or] = [
        { roomNumber: { [Op.like]: `%${keyword}%` } },
        { name: { [Op.like]: `%${keyword}%` } }
      ];
    }

    const rooms = await Room.findAll({
      where,
      order: [['roomNumber', 'ASC']]
    });

    res.json({
      success: true,
      data: rooms
    });
  } catch (error) {
    console.error('GetAllRooms error:', error);
    res.status(500).json({
      success: false,
      message: '获取房间列表失败',
      error: error.message
    });
  }
};

exports.getAvailableRooms = async (req, res) => {
  try {
    const rooms = await Room.findAll({
      where: { status: 'available' },
      order: [['roomNumber', 'ASC']]
    });

    res.json({
      success: true,
      data: rooms
    });
  } catch (error) {
    console.error('GetAvailableRooms error:', error);
    res.status(500).json({
      success: false,
      message: '获取可用房间失败',
      error: error.message
    });
  }
};

exports.getRoomById = async (req, res) => {
  try {
    const { id } = req.params;
    const room = await Room.findByPk(id);

    if (!room) {
      return res.status(404).json({
        success: false,
        message: '房间不存在'
      });
    }

    res.json({
      success: true,
      data: room
    });
  } catch (error) {
    console.error('GetRoomById error:', error);
    res.status(500).json({
      success: false,
      message: '获取房间信息失败',
      error: error.message
    });
  }
};

exports.createRoom = async (req, res) => {
  try {
    const { roomNumber } = req.body;

    const existingRoom = await Room.findOne({ where: { roomNumber } });
    if (existingRoom) {
      return res.status(400).json({
        success: false,
        message: '房间号已存在'
      });
    }

    const room = await Room.create(req.body);

    res.status(201).json({
      success: true,
      message: '创建成功',
      data: room
    });
  } catch (error) {
    console.error('CreateRoom error:', error);
    res.status(500).json({
      success: false,
      message: '创建房间失败',
      error: error.message
    });
  }
};

exports.updateRoom = async (req, res) => {
  try {
    const { id } = req.params;
    const room = await Room.findByPk(id);

    if (!room) {
      return res.status(404).json({
        success: false,
        message: '房间不存在'
      });
    }

    await Room.update(req.body, { where: { id } });

    const updatedRoom = await Room.findByPk(id);

    res.json({
      success: true,
      message: '更新成功',
      data: updatedRoom
    });
  } catch (error) {
    console.error('UpdateRoom error:', error);
    res.status(500).json({
      success: false,
      message: '更新房间失败',
      error: error.message
    });
  }
};

exports.deleteRoom = async (req, res) => {
  try {
    const { id } = req.params;
    const room = await Room.findByPk(id);

    if (!room) {
      return res.status(404).json({
        success: false,
        message: '房间不存在'
      });
    }

    await room.destroy();

    res.json({
      success: true,
      message: '删除成功'
    });
  } catch (error) {
    console.error('DeleteRoom error:', error);
    res.status(500).json({
      success: false,
      message: '删除房间失败',
      error: error.message
    });
  }
};

exports.updateRoomStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    const room = await Room.findByPk(id);
    if (!room) {
      return res.status(404).json({
        success: false,
        message: '房间不存在'
      });
    }

    await Room.update({ status }, { where: { id } });

    res.json({
      success: true,
      message: '状态更新成功'
    });
  } catch (error) {
    console.error('UpdateRoomStatus error:', error);
    res.status(500).json({
      success: false,
      message: '更新房间状态失败',
      error: error.message
    });
  }
};
