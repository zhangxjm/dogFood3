module.exports = (sequelize, DataTypes) => {
  const FeedingRecord = sequelize.define('FeedingRecord', {
    id: {
      type: DataTypes.BIGINT,
      primaryKey: true,
      autoIncrement: true
    },
    bookingId: {
      type: DataTypes.BIGINT,
      allowNull: false,
      comment: '预约单ID'
    },
    recordTime: {
      type: DataTypes.DATE,
      allowNull: false,
      comment: '记录时间'
    },
    type: {
      type: DataTypes.ENUM('feed', 'water', 'exercise', 'medication', 'grooming', 'health', 'other'),
      allowNull: false,
      comment: '记录类型：feed-喂食，water-喂水，exercise-运动，medication-用药，grooming-美容，health-健康检查，other-其他'
    },
    content: {
      type: DataTypes.TEXT,
      allowNull: false,
      comment: '记录内容'
    },
    amount: {
      type: DataTypes.STRING(100),
      comment: '数量/用量'
    },
    notes: {
      type: DataTypes.TEXT,
      comment: '备注'
    },
    operatorId: {
      type: DataTypes.BIGINT,
      comment: '操作人ID'
    },
    images: {
      type: DataTypes.TEXT,
      comment: '图片URLs，JSON数组格式'
    }
  }, {
    tableName: 'feeding_records',
    timestamps: true,
    paranoid: true
  });

  return FeedingRecord;
};
