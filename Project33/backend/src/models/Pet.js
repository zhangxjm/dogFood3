module.exports = (sequelize, DataTypes) => {
  const Pet = sequelize.define('Pet', {
    id: {
      type: DataTypes.BIGINT,
      primaryKey: true,
      autoIncrement: true
    },
    userId: {
      type: DataTypes.BIGINT,
      allowNull: false,
      comment: '所属用户ID'
    },
    name: {
      type: DataTypes.STRING(50),
      allowNull: false,
      comment: '宠物名称'
    },
    type: {
      type: DataTypes.ENUM('dog', 'cat', 'other'),
      allowNull: false,
      comment: '宠物类型：dog-狗，cat-猫，other-其他'
    },
    breed: {
      type: DataTypes.STRING(100),
      comment: '品种'
    },
    gender: {
      type: DataTypes.ENUM('male', 'female'),
      comment: '性别'
    },
    birthday: {
      type: DataTypes.DATE,
      comment: '出生日期'
    },
    weight: {
      type: DataTypes.DECIMAL(5, 2),
      comment: '体重(kg)'
    },
    description: {
      type: DataTypes.TEXT,
      comment: '描述/备注'
    },
    avatar: {
      type: DataTypes.STRING(255),
      comment: '头像URL'
    },
    isSterilized: {
      type: DataTypes.TINYINT,
      defaultValue: 0,
      comment: '是否绝育：0-否，1-是'
    },
    vaccineStatus: {
      type: DataTypes.TINYINT,
      defaultValue: 0,
      comment: '疫苗状态：0-未接种，1-已接种'
    }
  }, {
    tableName: 'pets',
    timestamps: true,
    paranoid: true
  });

  return Pet;
};
