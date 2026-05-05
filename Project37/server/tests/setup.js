const mysql = require('mysql2/promise');
require('dotenv').config({ path: '.env.test' });

const testConfig = {
  host: process.env.DB_HOST || 'localhost',
  port: process.env.DB_PORT || 3306,
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || 'root123456',
  multipleStatements: true
};

async function setupTestDatabase() {
  const connection = await mysql.createConnection(testConfig);
  
  const dbName = process.env.DB_NAME || 'snack_subscription_test';
  
  await connection.query(`DROP DATABASE IF EXISTS \`${dbName}\``);
  await connection.query(`CREATE DATABASE \`${dbName}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`);
  await connection.query(`USE \`${dbName}\``);
  
  await connection.query(`
    CREATE TABLE users (
      id INT PRIMARY KEY AUTO_INCREMENT,
      username VARCHAR(50) NOT NULL UNIQUE,
      password VARCHAR(255) NOT NULL,
      email VARCHAR(100),
      phone VARCHAR(20),
      address TEXT,
      role ENUM('user', 'admin') DEFAULT 'user',
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    CREATE TABLE packages (
      id INT PRIMARY KEY AUTO_INCREMENT,
      name VARCHAR(100) NOT NULL,
      description TEXT,
      price DECIMAL(10,2) NOT NULL,
      duration INT NOT NULL COMMENT '订阅时长(天)',
      image VARCHAR(255),
      status ENUM('active', 'inactive') DEFAULT 'active',
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    CREATE TABLE subscriptions (
      id INT PRIMARY KEY AUTO_INCREMENT,
      user_id INT NOT NULL,
      package_id INT NOT NULL,
      start_date DATE NOT NULL,
      end_date DATE NOT NULL,
      status ENUM('active', 'paused', 'expired', 'cancelled') DEFAULT 'active',
      total_amount DECIMAL(10,2) NOT NULL,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
      FOREIGN KEY (user_id) REFERENCES users(id),
      FOREIGN KEY (package_id) REFERENCES packages(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    CREATE TABLE orders (
      id INT PRIMARY KEY AUTO_INCREMENT,
      order_no VARCHAR(50) NOT NULL UNIQUE,
      user_id INT NOT NULL,
      subscription_id INT,
      total_amount DECIMAL(10,2) NOT NULL,
      status ENUM('pending', 'paid', 'shipped', 'delivered', 'cancelled') DEFAULT 'pending',
      address TEXT NOT NULL,
      phone VARCHAR(20),
      remark TEXT,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
      FOREIGN KEY (user_id) REFERENCES users(id),
      FOREIGN KEY (subscription_id) REFERENCES subscriptions(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    CREATE TABLE snacks (
      id INT PRIMARY KEY AUTO_INCREMENT,
      name VARCHAR(100) NOT NULL,
      description TEXT,
      price DECIMAL(10,2) NOT NULL,
      stock INT DEFAULT 0,
      image VARCHAR(255),
      category VARCHAR(50),
      status ENUM('active', 'inactive') DEFAULT 'active',
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    CREATE TABLE deliveries (
      id INT PRIMARY KEY AUTO_INCREMENT,
      order_id INT NOT NULL,
      delivery_date DATE,
      delivery_company VARCHAR(100),
      tracking_no VARCHAR(100),
      status ENUM('pending', 'shipped', 'in_transit', 'delivered', 'failed') DEFAULT 'pending',
      address TEXT,
      remark TEXT,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
      FOREIGN KEY (order_id) REFERENCES orders(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    CREATE TABLE package_snacks (
      id INT PRIMARY KEY AUTO_INCREMENT,
      package_id INT NOT NULL,
      snack_id INT NOT NULL,
      quantity INT DEFAULT 1,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      FOREIGN KEY (package_id) REFERENCES packages(id),
      FOREIGN KEY (snack_id) REFERENCES snacks(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    CREATE TABLE order_items (
      id INT PRIMARY KEY AUTO_INCREMENT,
      order_id INT NOT NULL,
      snack_id INT NOT NULL,
      quantity INT NOT NULL,
      price DECIMAL(10,2) NOT NULL,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      FOREIGN KEY (order_id) REFERENCES orders(id),
      FOREIGN KEY (snack_id) REFERENCES snacks(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  `);
  
  await connection.query(`
    INSERT INTO packages (name, description, price, duration, status) VALUES 
    ('测试套餐', '测试套餐描述', 99.00, 30, 'active'),
    ('测试套餐2', '测试套餐描述2', 199.00, 90, 'active')
  `);
  
  await connection.query(`
    INSERT INTO snacks (name, description, price, stock, category, status) VALUES 
    ('测试零食', '测试零食描述', 25.00, 100, '测试分类', 'active')
  `);
  
  await connection.end();
}

async function cleanupTestDatabase() {
  const connection = await mysql.createConnection(testConfig);
  const dbName = process.env.DB_NAME || 'snack_subscription_test';
  
  try {
    await connection.query(`DROP DATABASE IF EXISTS \`${dbName}\``);
  } catch (error) {
    console.error('清理测试数据库失败:', error.message);
  } finally {
    await connection.end();
  }
}

module.exports = {
  setupTestDatabase,
  cleanupTestDatabase
};
