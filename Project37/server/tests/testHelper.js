const request = require('supertest');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const db = require('../config/database');

function getRequest() {
  return request(`http://localhost:${process.env.PORT || 3002}`);
}

async function createTestUser(username = 'testuser', password = 'test123', role = 'user') {
  const hashedPassword = await bcrypt.hash(password, 10);
  
  const [result] = await db.query(
    'INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)',
    [username, hashedPassword, `${username}@test.com`, role]
  );
  
  const token = jwt.sign(
    { id: result.insertId, username, role },
    process.env.JWT_SECRET,
    { expiresIn: process.env.JWT_EXPIRES_IN || '1h' }
  );
  
  return {
    id: result.insertId,
    username,
    role,
    token
  };
}

async function createTestPackage(name = '测试套餐', price = 99.00, duration = 30) {
  const [result] = await db.query(
    'INSERT INTO packages (name, description, price, duration, status) VALUES (?, ?, ?, ?, ?)',
    [name, `${name}描述`, price, duration, 'active']
  );
  
  return {
    id: result.insertId,
    name,
    price,
    duration
  };
}

async function createTestSubscription(userId, packageId) {
  const [packages] = await db.query('SELECT * FROM packages WHERE id = ?', [packageId]);
  const pkg = packages[0];
  
  const startDate = new Date();
  const endDate = new Date();
  endDate.setDate(endDate.getDate() + pkg.duration);
  
  const [result] = await db.query(
    `INSERT INTO subscriptions (user_id, package_id, start_date, end_date, status, total_amount)
     VALUES (?, ?, ?, ?, ?, ?)`,
    [userId, packageId, startDate, endDate, 'active', pkg.price]
  );
  
  return {
    id: result.insertId,
    user_id: userId,
    package_id: packageId
  };
}

async function createTestOrder(userId, address = '测试地址') {
  const moment = require('moment');
  const timestamp = moment().format('YYYYMMDDHHmmss');
  const random = Math.floor(Math.random() * 10000).toString().padStart(4, '0');
  const orderNo = `SN${timestamp}${random}`;
  
  const [result] = await db.query(
    `INSERT INTO orders (order_no, user_id, total_amount, status, address)
     VALUES (?, ?, ?, ?, ?)`,
    [orderNo, userId, 99.00, 'pending', address]
  );
  
  return {
    id: result.insertId,
    order_no: orderNo
  };
}

async function cleanupDatabase() {
  await db.query('SET FOREIGN_KEY_CHECKS = 0');
  await db.query('DELETE FROM order_items');
  await db.query('DELETE FROM package_snacks');
  await db.query('DELETE FROM deliveries');
  await db.query('DELETE FROM orders');
  await db.query('DELETE FROM subscriptions');
  await db.query('DELETE FROM packages');
  await db.query('DELETE FROM snacks');
  await db.query('DELETE FROM users WHERE username != "admin"');
  await db.query('SET FOREIGN_KEY_CHECKS = 1');
}

module.exports = {
  getRequest,
  createTestUser,
  createTestPackage,
  createTestSubscription,
  createTestOrder,
  cleanupDatabase,
  db
};
