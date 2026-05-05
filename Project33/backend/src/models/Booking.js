module.exports = (sequelize, DataTypes) => {
  const Booking = sequelize.define('Booking', {
    id: {
      type: DataTypes.BIGINT,
      primaryKey: true,
      autoIncrement: true
    },
    bookingNo: {
      type: DataTypes.STRING(50),
      allowNull: false,
      unique: true,
      comment: '预约单号'
    },
    userId: {
      type: DataTypes.BIGINT,
      allowNull: false,
      comment: '用户ID'
    },
    petId: {
      type: DataTypes.BIGINT,
      allowNull: false,
      comment: '宠物ID'
    },
    roomId: {
      type: DataTypes.BIGINT,
      allowNull: false,
      comment: '房间ID'
    },
    checkInDate: {
      type: DataTypes.DATE,
      allowNull: false,
      comment: '入住日期'
    },
    checkOutDate: {
      type: DataTypes.DATE,
      allowNull: false,
      comment: '预计离店日期'
    },
    actualCheckInDate: {
      type: DataTypes.DATE,
      comment: '实际入住日期'
    },
    actualCheckOutDate: {
      type: DataTypes.DATE,
      comment: '实际离店日期'
    },
    duration: {
      type: DataTypes.INTEGER,
      comment: '寄养天数'
    },
    roomPrice: {
      type: DataTypes.DECIMAL(10, 2),
      comment: '房间单价/天'
    },
    baseAmount: {
      type: DataTypes.DECIMAL(10, 2),
      comment: '基础金额'
    },
    extraAmount: {
      type: DataTypes.DECIMAL(10, 2),
      defaultValue: 0,
      comment: '额外费用'
    },
    totalAmount: {
      type: DataTypes.DECIMAL(10, 2),
      comment: '总金额'
    },
    deposit: {
      type: DataTypes.DECIMAL(10, 2),
      defaultValue: 0,
      comment: '押金'
    },
    specialRequests: {
      type: DataTypes.TEXT,
      comment: '特殊要求'
    },
    status: {
      type: DataTypes.ENUM('pending', 'confirmed', 'checkin', 'checkout', 'completed', 'cancelled'),
      defaultValue: 'pending',
      comment: '状态：pending-待确认，confirmed-已确认，checkin-已入住，checkout-已退房，completed-已完成，cancelled-已取消'
    },
    remark: {
      type: DataTypes.TEXT,
      comment: '备注'
    }
  }, {
    tableName: 'bookings',
    timestamps: true,
    paranoid: true
  });

  return Booking;
};
