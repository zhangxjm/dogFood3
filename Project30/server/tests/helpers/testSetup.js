const mysql = require('mysql2/promise');
const bcrypt = require('bcryptjs');
const fs = require('fs');
const path = require('path');

if (process.env.NODE_ENV === 'test') {
  require('dotenv').config({ path: '.env.test' });
} else {
  require('dotenv').config();
}

async function createTestDatabase() {
  const connection = await mysql.createConnection({
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    multipleStatements: true
  });

  try {
    const sql = fs.readFileSync(path.join(__dirname, '../../database/test-init.sql'), 'utf8');
    await connection.query(sql);
    console.log('Test database created successfully');
  } finally {
    await connection.end();
  }
}

async function clearTestDatabase() {
  const connection = await mysql.createConnection({
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_NAME
  });

  try {
    await connection.query('SET FOREIGN_KEY_CHECKS = 0');
    await connection.query('TRUNCATE TABLE order_progress_logs');
    await connection.query('TRUNCATE TABLE order_status_logs');
    await connection.query('TRUNCATE TABLE transactions');
    await connection.query('TRUNCATE TABLE reviews');
    await connection.query('TRUNCATE TABLE orders');
    await connection.query('DELETE FROM users WHERE role != "admin"');
    await connection.query('TRUNCATE TABLE categories');
    await connection.query(`
      INSERT INTO categories (name, description, icon, sort_order) VALUES
      ('代取快递', '帮助取快递并送达指定地点', 'package', 1),
      ('代买物品', '帮助购买生活用品、食品等', 'shopping', 2),
      ('代送文件', '帮助递送文件、资料等', 'document', 3),
      ('代取外卖', '帮助取外卖并送达', 'food', 4),
      ('其他服务', '其他类型的跑腿服务', 'more', 5)
    `);
    await connection.query('SET FOREIGN_KEY_CHECKS = 1');
  } finally {
    await connection.end();
  }
}

async function createTestUser(overrides = {}) {
  const connection = await mysql.createConnection({
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_NAME
  });

  try {
    const password = overrides.password || 'test123456';
    const hashedPassword = await bcrypt.hash(password, 10);
    
    const [result] = await connection.query(`
      INSERT INTO users (username, password, email, phone, real_name, student_id, role, status)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    `, [
      overrides.username || `testuser_${Date.now()}`,
      hashedPassword,
      overrides.email || `test_${Date.now()}@test.com`,
      overrides.phone || '13812345678',
      overrides.real_name || '测试用户',
      overrides.student_id || '2024001',
      overrides.role || 'user',
      overrides.status || 'active'
    ]);

    return {
      id: result.insertId,
      username: overrides.username || `testuser_${Date.now()}`,
      password: password,
      email: overrides.email || `test_${Date.now()}@test.com`,
      role: overrides.role || 'user'
    };
  } finally {
    await connection.end();
  }
}

async function createTestOrder(publisherId, overrides = {}) {
  const connection = await mysql.createConnection({
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_NAME
  });

  try {
    const [result] = await connection.query(`
      INSERT INTO orders (
        publisher_id, category_id, title, description, reward,
        location_pickup, location_dropoff, status
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    `, [
      publisherId,
      overrides.category_id || 1,
      overrides.title || '测试订单',
      overrides.description || '这是一个测试订单',
      overrides.reward || 10.00,
      overrides.location_pickup || '南门菜鸟驿站',
      overrides.location_dropoff || '宿舍A栋101',
      overrides.status || 'published'
    ]);

    return {
      id: result.insertId,
      publisher_id: publisherId,
      title: overrides.title || '测试订单'
    };
  } finally {
    await connection.end();
  }
}

module.exports = {
  createTestDatabase,
  clearTestDatabase,
  createTestUser,
  createTestOrder
};
