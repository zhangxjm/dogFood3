const { Op } = require('sequelize');
const { Booking, Pet, Room, User } = require('../models');

const generateBookingNo = () => {
  const date = new Date();
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const random = Math.random().toString(36).substring(2, 8).toUpperCase();
  return `BK${year}${month}${day}${random}`;
};

const calculateDuration = (startDate, endDate) => {
  const start = new Date(startDate);
  const end = new Date(endDate);
  const diffTime = Math.abs(end - start);
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
  return diffDays > 0 ? diffDays : 1;
};

exports.getMyBookings = async (req, res) => {
  try {
    const { status, page = 1, pageSize = 10 } = req.query;
    const offset = (page - 1) * pageSize;

    const where = { userId: req.user.id };
    if (status) {
      where.status = status;
    }

    const { count, rows } = await Booking.findAndCountAll({
      where,
      include: [
        {
          model: Pet,
          as: 'pet',
          attributes: ['id', 'name', 'type', 'breed']
        },
        {
          model: Room,
          as: 'room',
          attributes: ['id', 'roomNumber', 'name', 'type']
        }
      ],
      offset,
      limit: parseInt(pageSize),
      order: [['createdAt', 'DESC']]
    });

    res.json({
      success: true,
      data: {
        list: rows,
        total: count,
        page: parseInt(page),
        pageSize: parseInt(pageSize),
        totalPages: Math.ceil(count / pageSize)
      }
    });
  } catch (error) {
    console.error('GetMyBookings error:', error);
    res.status(500).json({
      success: false,
      message: '获取预约列表失败',
      error: error.message
    });
  }
};

exports.getAllBookings = async (req, res) => {
  try {
    const { status, keyword, page = 1, pageSize = 10 } = req.query;
    const offset = (page - 1) * pageSize;

    const where = {};
    if (status) {
      where.status = status;
    }

    const { count, rows } = await Booking.findAndCountAll({
      where,
      include: [
        {
          model: User,
          as: 'user',
          attributes: ['id', 'username', 'realName', 'phone']
        },
        {
          model: Pet,
          as: 'pet',
          attributes: ['id', 'name', 'type', 'breed']
        },
        {
          model: Room,
          as: 'room',
          attributes: ['id', 'roomNumber', 'name', 'type', 'pricePerDay']
        }
      ],
      offset,
      limit: parseInt(pageSize),
      order: [['createdAt', 'DESC']]
    });

    res.json({
      success: true,
      data: {
        list: rows,
        total: count,
        page: parseInt(page),
        pageSize: parseInt(pageSize),
        totalPages: Math.ceil(count / pageSize)
      }
    });
  } catch (error) {
    console.error('GetAllBookings error:', error);
    res.status(500).json({
      success: false,
      message: '获取预约列表失败',
      error: error.message
    });
  }
};

exports.getBookingById = async (req, res) => {
  try {
    const { id } = req.params;
    const booking = await Booking.findByPk(id, {
      include: [
        {
          model: User,
          as: 'user',
          attributes: ['id', 'username', 'realName', 'phone']
        },
        {
          model: Pet,
          as: 'pet'
        },
        {
          model: Room,
          as: 'room'
        }
      ]
    });

    if (!booking) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    if (req.user.role === 'customer' && booking.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限查看该预约'
      });
    }

    res.json({
      success: true,
      data: booking
    });
  } catch (error) {
    console.error('GetBookingById error:', error);
    res.status(500).json({
      success: false,
      message: '获取预约信息失败',
      error: error.message
    });
  }
};

exports.createBooking = async (req, res) => {
  try {
    const { petId, roomId, checkInDate, checkOutDate, specialRequests } = req.body;

    const pet = await Pet.findByPk(petId);
    if (!pet) {
      return res.status(404).json({
        success: false,
        message: '宠物不存在'
      });
    }

    if (req.user.role === 'customer' && pet.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限预约该宠物'
      });
    }

    const room = await Room.findByPk(roomId);
    if (!room) {
      return res.status(404).json({
        success: false,
        message: '房间不存在'
      });
    }

    if (room.status !== 'available') {
      return res.status(400).json({
        success: false,
        message: '房间不可用'
      });
    }

    const conflictingBookings = await Booking.findOne({
      where: {
        roomId,
        status: { [Op.in]: ['pending', 'confirmed', 'checkin'] },
        [Op.or]: [
          {
            checkInDate: { [Op.lte]: checkOutDate },
            checkOutDate: { [Op.gte]: checkInDate }
          }
        ]
      }
    });

    if (conflictingBookings) {
      return res.status(400).json({
        success: false,
        message: '该时间段房间已被预约'
      });
    }

    const duration = calculateDuration(checkInDate, checkOutDate);
    const baseAmount = room.pricePerDay * duration;

    const booking = await Booking.create({
      bookingNo: generateBookingNo(),
      userId: req.user.role === 'customer' ? req.user.id : req.body.userId || req.user.id,
      petId,
      roomId,
      checkInDate,
      checkOutDate,
      duration,
      roomPrice: room.pricePerDay,
      baseAmount,
      totalAmount: baseAmount,
      specialRequests,
      status: 'pending'
    });

    res.status(201).json({
      success: true,
      message: '预约成功',
      data: booking
    });
  } catch (error) {
    console.error('CreateBooking error:', error);
    res.status(500).json({
      success: false,
      message: '创建预约失败',
      error: error.message
    });
  }
};

exports.updateBookingStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    const booking = await Booking.findByPk(id);
    if (!booking) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    const updateData = { status };
    
    if (status === 'checkin') {
      updateData.actualCheckInDate = new Date();
      await Room.update({ status: 'occupied' }, { where: { id: booking.roomId } });
    } else if (status === 'checkout') {
      updateData.actualCheckOutDate = new Date();
      await Room.update({ status: 'available' }, { where: { id: booking.roomId } });
    } else if (status === 'cancelled') {
      const currentStatus = booking.status;
      if (currentStatus === 'checkin') {
        await Room.update({ status: 'available' }, { where: { id: booking.roomId } });
      }
    }

    await Booking.update(updateData, { where: { id } });

    res.json({
      success: true,
      message: '状态更新成功'
    });
  } catch (error) {
    console.error('UpdateBookingStatus error:', error);
    res.status(500).json({
      success: false,
      message: '更新预约状态失败',
      error: error.message
    });
  }
};

exports.cancelBooking = async (req, res) => {
  try {
    const { id } = req.params;

    const booking = await Booking.findByPk(id);
    if (!booking) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    if (req.user.role === 'customer' && booking.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限取消该预约'
      });
    }

    if (!['pending', 'confirmed'].includes(booking.status)) {
      return res.status(400).json({
        success: false,
        message: '该状态下无法取消预约'
      });
    }

    await Booking.update({ status: 'cancelled' }, { where: { id } });

    res.json({
      success: true,
      message: '预约已取消'
    });
  } catch (error) {
    console.error('CancelBooking error:', error);
    res.status(500).json({
      success: false,
      message: '取消预约失败',
      error: error.message
    });
  }
};
