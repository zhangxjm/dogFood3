module.exports = (sequelize, DataTypes) => {
  const Order = sequelize.define('Order', {
    id: {
      type: DataTypes.BIGINT,
      primaryKey: true,
      autoIncrement: true
    },
    orderNo: {
      type: DataTypes.STRING(50),
      allowNull: false,
      unique: true,
      comment: '订单号'
    },
    userId: {
      type: DataTypes.BIGINT,
      allowNull: false,
      comment: '用户ID'
    },
    bookingId: {
      type: DataTypes.BIGINT,
      comment: '关联预约单ID'
    },
    type: {
      type: DataTypes.ENUM('boarding', 'service', 'product'),
      defaultValue: 'boarding',
      comment: '订单类型：boarding-寄养，service-服务，product-产品'
    },
    title: {
      type: DataTypes.STRING(200),
      comment: '订单标题'
    },
    baseAmount: {
      type: DataTypes.DECIMAL(10, 2),
      defaultValue: 0,
      comment: '基础金额'
    },
    extraAmount: {
      type: DataTypes.DECIMAL(10, 2),
      defaultValue: 0,
      comment: '额外费用'
    },
    discount: {
      type: DataTypes.DECIMAL(10, 2),
      defaultValue: 0,
      comment: '折扣/优惠'
    },
    totalAmount: {
      type: DataTypes.DECIMAL(10, 2),
      comment: '应付金额'
    },
    paidAmount: {
      type: DataTypes.DECIMAL(10, 2),
      defaultValue: 0,
      comment: '实付金额'
    },
    paymentMethod: {
      type: DataTypes.ENUM('cash', 'wechat', 'alipay', 'card', 'other'),
      comment: '支付方式：cash-现金，wechat-微信，alipay-支付宝，card-银行卡，other-其他'
    },
    paymentTime: {
      type: DataTypes.DATE,
      comment: '支付时间'
    },
    status: {
      type: DataTypes.ENUM('pending', 'paid', 'cancelled', 'refunded'),
      defaultValue: 'pending',
      comment: '状态：pending-待支付，paid-已支付，cancelled-已取消，refunded-已退款'
    },
    remark: {
      type: DataTypes.TEXT,
      comment: '备注'
    },
    details: {
      type: DataTypes.TEXT,
      comment: '订单明细(JSON格式)'
    }
  }, {
    tableName: 'orders',
    timestamps: true,
    paranoid: true
  });

  return Order;
};
