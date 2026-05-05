const Sequelize = require('sequelize');
const path = require('path');
require('dotenv').config({ path: path.join(__dirname, '../../.env') });

const sequelize = new Sequelize(
  process.env.DB_NAME,
  process.env.DB_USER,
  process.env.DB_PASSWORD,
  {
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    dialect: 'mysql',
    timezone: '+08:00',
    logging: process.env.NODE_ENV === 'development' ? console.log : false,
    pool: {
      max: 5,
      min: 0,
      acquire: 30000,
      idle: 10000
    }
  }
);

const db = {};

db.Sequelize = Sequelize;
db.sequelize = sequelize;

db.User = require('./User')(sequelize, Sequelize.DataTypes);
db.Pet = require('./Pet')(sequelize, Sequelize.DataTypes);
db.Room = require('./Room')(sequelize, Sequelize.DataTypes);
db.Booking = require('./Booking')(sequelize, Sequelize.DataTypes);
db.FeedingRecord = require('./FeedingRecord')(sequelize, Sequelize.DataTypes);
db.Order = require('./Order')(sequelize, Sequelize.DataTypes);

db.Pet.belongsTo(db.User, { foreignKey: 'userId', as: 'owner' });
db.User.hasMany(db.Pet, { foreignKey: 'userId', as: 'pets' });

db.Booking.belongsTo(db.User, { foreignKey: 'userId', as: 'user' });
db.Booking.belongsTo(db.Pet, { foreignKey: 'petId', as: 'pet' });
db.Booking.belongsTo(db.Room, { foreignKey: 'roomId', as: 'room' });

db.User.hasMany(db.Booking, { foreignKey: 'userId', as: 'bookings' });
db.Pet.hasMany(db.Booking, { foreignKey: 'petId', as: 'bookings' });
db.Room.hasMany(db.Booking, { foreignKey: 'roomId', as: 'bookings' });

db.FeedingRecord.belongsTo(db.Booking, { foreignKey: 'bookingId', as: 'booking' });
db.FeedingRecord.belongsTo(db.User, { foreignKey: 'operatorId', as: 'operator' });

db.Booking.hasMany(db.FeedingRecord, { foreignKey: 'bookingId', as: 'feedingRecords' });

db.Order.belongsTo(db.User, { foreignKey: 'userId', as: 'user' });
db.Order.belongsTo(db.Booking, { foreignKey: 'bookingId', as: 'booking' });

db.User.hasMany(db.Order, { foreignKey: 'userId', as: 'orders' });
db.Booking.hasMany(db.Order, { foreignKey: 'bookingId', as: 'orders' });

module.exports = db;
