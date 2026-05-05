module.exports = (sequelize, DataTypes) => {
  const Room = sequelize.define('Room', {
    id: {
      type: DataTypes.BIGINT,
      primaryKey: true,
      autoIncrement: true
    },
    roomNumber: {
      type: DataTypes.STRING(20),
      allowNull: false,
      unique: true,
      comment: '房间编号'
    },
    name: {
      type: DataTypes.STRING(100),
      comment: '房间名称'
    },
    type: {
      type: DataTypes.ENUM('standard', 'premium', 'luxury'),
      defaultValue: 'standard',
      comment: '房间类型：standard-标准间，premium-高级间，luxury-豪华间'
    },
    capacity: {
      type: DataTypes.INTEGER,
      defaultValue: 1,
      comment: '容纳宠物数量'
    },
    pricePerDay: {
      type: DataTypes.DECIMAL(10, 2),
      allowNull: false,
      comment: '每日价格'
    },
    description: {
      type: DataTypes.TEXT,
      comment: '房间描述'
    },
    status: {
      type: DataTypes.ENUM('available', 'occupied', 'maintenance', 'cleaning'),
      defaultValue: 'available',
      comment: '状态：available-可用，occupied-已占用，maintenance-维护中，cleaning-清洁中'
    },
    images: {
      type: DataTypes.TEXT,
      comment: '图片URLs，JSON数组格式'
    }
  }, {
    tableName: 'rooms',
    timestamps: true,
    paranoid: true
  });

  return Room;
};
