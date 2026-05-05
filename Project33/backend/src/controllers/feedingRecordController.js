const { Op } = require('sequelize');
const { FeedingRecord, Booking, User } = require('../models');

exports.getRecordsByBooking = async (req, res) => {
  try {
    const { bookingId } = req.params;
    
    const booking = await Booking.findByPk(bookingId);
    if (!booking) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    if (req.user.role === 'customer' && booking.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限查看该预约的记录'
      });
    }

    const records = await FeedingRecord.findAll({
      where: { bookingId },
      include: [
        {
          model: User,
          as: 'operator',
          attributes: ['id', 'realName']
        }
      ],
      order: [['recordTime', 'DESC']]
    });

    res.json({
      success: true,
      data: records
    });
  } catch (error) {
    console.error('GetRecordsByBooking error:', error);
    res.status(500).json({
      success: false,
      message: '获取记录失败',
      error: error.message
    });
  }
};

exports.createRecord = async (req, res) => {
  try {
    const { bookingId, type, content, amount, notes, images } = req.body;

    const booking = await Booking.findByPk(bookingId);
    if (!booking) {
      return res.status(404).json({
        success: false,
        message: '预约不存在'
      });
    }

    const record = await FeedingRecord.create({
      bookingId,
      recordTime: new Date(),
      type,
      content,
      amount,
      notes,
      images,
      operatorId: req.user.id
    });

    res.status(201).json({
      success: true,
      message: '记录创建成功',
      data: record
    });
  } catch (error) {
    console.error('CreateRecord error:', error);
    res.status(500).json({
      success: false,
      message: '创建记录失败',
      error: error.message
    });
  }
};

exports.updateRecord = async (req, res) => {
  try {
    const { id } = req.params;
    const record = await FeedingRecord.findByPk(id);

    if (!record) {
      return res.status(404).json({
        success: false,
        message: '记录不存在'
      });
    }

    await FeedingRecord.update(req.body, { where: { id } });

    const updatedRecord = await FeedingRecord.findByPk(id, {
      include: [
        {
          model: User,
          as: 'operator',
          attributes: ['id', 'realName']
        }
      ]
    });

    res.json({
      success: true,
      message: '更新成功',
      data: updatedRecord
    });
  } catch (error) {
    console.error('UpdateRecord error:', error);
    res.status(500).json({
      success: false,
      message: '更新记录失败',
      error: error.message
    });
  }
};

exports.deleteRecord = async (req, res) => {
  try {
    const { id } = req.params;
    const record = await FeedingRecord.findByPk(id);

    if (!record) {
      return res.status(404).json({
        success: false,
        message: '记录不存在'
      });
    }

    await record.destroy();

    res.json({
      success: true,
      message: '删除成功'
    });
  } catch (error) {
    console.error('DeleteRecord error:', error);
    res.status(500).json({
      success: false,
      message: '删除记录失败',
      error: error.message
    });
  }
};
