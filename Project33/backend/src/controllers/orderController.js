const { Op } = require('sequelize');
const { Order, Booking, User, Room } = require('../models');

const generateOrderNo = () => {
  const date = new Date();
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const random = Math.random().toString(36).substring(2, 8).toUpperCase();
  return `ORD${year}${month}${day}${random}`;
};

exports.getMyOrders = async (req, res) => {
  try {
    const { status, page = 1, pageSize = 10 } = req.query;
    const offset = (page - 1) * pageSize;

    const where = { userId: req.user.id };
    if (status) {
      where.status = status;
    }

    const { count, rows } = await Order.findAndCountAll({
      where,
      include: [
        {
          model: Booking,
          as: 'booking',
          include: [
            { model: Room, as: 'room', attributes: ['id', 'roomNumber', 'name'] }
          ]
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
    console.error('GetMyOrders error:', error);
    res.status(500).json({
      success: false,
      message: '获取订单列表失败',
      error: error.message
    });
  }
};

exports.getAllOrders = async (req, res) => {
  try {
    const { status, keyword, page = 1, pageSize = 10 } = req.query;
    const offset = (page - 1) * pageSize;

    const where = {};
    if (status) {
      where.status = status;
    }

    const { count, rows } = await Order.findAndCountAll({
      where,
      include: [
        {
          model: User,
          as: 'user',
          attributes: ['id', 'username', 'realName', 'phone']
        },
        {
          model: Booking,
          as: 'booking',
          include: [
            { model: Room, as: 'room', attributes: ['id', 'roomNumber', 'name'] }
          ]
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
    console.error('GetAllOrders error:', error);
    res.status(500).json({
      success: false,
      message: '获取订单列表失败',
      error: error.message
    });
  }
};

exports.getOrderById = async (req, res) => {
  try {
    const { id } = req.params;
    const order = await Order.findByPk(id, {
      include: [
        {
          model: User,
          as: 'user',
          attributes: ['id', 'username', 'realName', 'phone']
        },
        {
          model: Booking,
          as: 'booking',
          include: [
            { model: Room, as: 'room' }
          ]
        }
      ]
    });

    if (!order) {
      return res.status(404).json({
        success: false,
        message: '订单不存在'
      });
    }

    if (req.user.role === 'customer' && order.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限查看该订单'
      });
    }

    res.json({
      success: true,
      data: order
    });
  } catch (error) {
    console.error('GetOrderById error:', error);
    res.status(500).json({
      success: false,
      message: '获取订单信息失败',
      error: error.message
    });
  }
};

exports.createOrderFromBooking = async (req, res) => {
  try {
    const { bookingId } = req.body;

    const booking = await Booking.findByPk(bookingId, {
      include: [
        { model: User, as: 'user' },
        { model: Room, as: 'room' }
      ]
    });

    if (!booking) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    const existingOrder = await Order.findOne({
      where: { bookingId, status: { [Op.in]: ['pending', 'paid'] } }
    });

    if (existingOrder) {
      return res.status(400).json({
        success: false,
        message: '该预约已存在未完成的订单'
      });
    }

    const details = {
      room: {
        roomNumber: booking.room.roomNumber,
        name: booking.room.name,
        pricePerDay: booking.roomPrice,
        checkInDate: booking.checkInDate,
        checkOutDate: booking.checkOutDate,
        duration: booking.duration
      },
      baseAmount: booking.baseAmount,
      extraAmount: booking.extraAmount
    };

    const totalAmount = (booking.baseAmount || 0) + (booking.extraAmount || 0);

    const order = await Order.create({
      orderNo: generateOrderNo(),
      userId: booking.userId,
      bookingId,
      type: 'boarding',
      title: `${booking.room.roomNumber} 寄养服务`,
      baseAmount: booking.baseAmount,
      extraAmount: booking.extraAmount,
      discount: 0,
      totalAmount,
      status: 'pending',
      details: JSON.stringify(details)
    });

    res.status(201).json({
      success: true,
      message: '订单创建成功',
      data: order
    });
  } catch (error) {
    console.error('CreateOrderFromBooking error:', error);
    res.status(500).json({
      success: false,
      message: '创建订单失败',
      error: error.message
    });
  }
};

exports.payOrder = async (req, res) => {
  try {
    const { id } = req.params;
    const { paymentMethod } = req.body;

    const order = await Order.findByPk(id);
    if (!order) {
      return res.status(404).json({
        success: false,
        message: '订单不存在'
      });
    }

    if (req.user.role === 'customer' && order.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限支付该订单'
      });
    }

    if (order.status !== 'pending') {
      return res.status(400).json({
        success: false,
        message: '该订单无法支付'
      });
    }

    await Order.update(
      {
        status: 'paid',
        paidAmount: order.totalAmount,
        paymentMethod,
        paymentTime: new Date()
      },
      { where: { id } }
    );

    res.json({
      success: true,
      message: '支付成功'
    });
  } catch (error) {
    console.error('PayOrder error:', error);
    res.status(500).json({
      success: false,
      message: '支付失败',
      error: error.message
    });
  }
};

exports.updateOrderStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    const order = await Order.findByPk(id);
    if (!order) {
      return res.status(404).json({
        success: false,
        message: '订单不存在'
      });
    }

    await Order.update({ status }, { where: { id } });

    res.json({
      success: true,
      message: '状态更新成功'
    });
  } catch (error) {
    console.error('UpdateOrderStatus error:', error);
    res.status(500).json({
      success: false,
      message: '更新订单状态失败',
      error: error.message
    });
  }
};

exports.getStatistics = async (req, res) => {
  try {
    const { startDate, endDate } = req.query;

    const where = {};
    if (startDate && endDate) {
      where.createdAt = {
        [Op.between]: [new Date(startDate), new Date(endDate)]
      };
    }

    const totalOrders = await Order.count({ where });
    const paidOrders = await Order.count({
      where: { ...where, status: 'paid' }
    });
    const totalRevenue = await Order.sum('paidAmount', {
      where: { ...where, status: 'paid' }
    });

    const pendingBookings = await Booking.count({
      where: { status: 'pending' }
    });
    const checkinBookings = await Booking.count({
      where: { status: 'checkin' }
    });

    const availableRooms = await Room.count({
      where: { status: 'available' }
    });
    const occupiedRooms = await Room.count({
      where: { status: 'occupied' }
    });

    res.json({
      success: true,
      data: {
        totalOrders,
        paidOrders,
        totalRevenue: totalRevenue || 0,
        pendingBookings,
        checkinBookings,
        availableRooms,
        occupiedRooms
      }
    });
  } catch (error) {
    console.error('GetStatistics error:', error);
    res.status(500).json({
      success: false,
      message: '获取统计数据失败',
      error: error.message
    });
  }
};
