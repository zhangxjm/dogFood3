const mysql = require('mysql2/promise');
require('dotenv').config();
const bcrypt = require('bcryptjs');

const createTables = async () => {
  try {
    const connection = await mysql.createConnection({
      host: process.env.DB_HOST,
      port: process.env.DB_PORT,
      user: process.env.DB_USER,
      password: process.env.DB_PASSWORD
    });

    console.log('正在连接数据库...');

    await connection.query(`CREATE DATABASE IF NOT EXISTS ${process.env.DB_NAME} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`);
    await connection.query(`USE ${process.env.DB_NAME}`);

    console.log('数据库创建成功，开始创建表...');

    await connection.query(`
      CREATE TABLE IF NOT EXISTS users (
        id INT AUTO_INCREMENT PRIMARY KEY,
        username VARCHAR(50) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        role ENUM('admin', 'employee') NOT NULL DEFAULT 'employee',
        name VARCHAR(50) NOT NULL,
        phone VARCHAR(20),
        email VARCHAR(100),
        status ENUM('active', 'inactive') NOT NULL DEFAULT 'active',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    `);
    console.log('users表创建成功');

    await connection.query(`
      CREATE TABLE IF NOT EXISTS services (
        id INT AUTO_INCREMENT PRIMARY KEY,
        name VARCHAR(100) NOT NULL,
        category ENUM('nail', 'eyelash', 'both') NOT NULL DEFAULT 'nail',
        description TEXT,
        price DECIMAL(10, 2) NOT NULL,
        duration INT NOT NULL COMMENT '服务时长（分钟）',
        status ENUM('active', 'inactive') NOT NULL DEFAULT 'active',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    `);
    console.log('services表创建成功');

    await connection.query(`
      CREATE TABLE IF NOT EXISTS technicians (
        id INT AUTO_INCREMENT PRIMARY KEY,
        user_id INT,
        name VARCHAR(50) NOT NULL,
        phone VARCHAR(20),
        avatar VARCHAR(255),
        skills TEXT COMMENT '技能，JSON格式',
        status ENUM('active', 'inactive') NOT NULL DEFAULT 'active',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    `);
    console.log('technicians表创建成功');

    await connection.query(`
      CREATE TABLE IF NOT EXISTS schedules (
        id INT AUTO_INCREMENT PRIMARY KEY,
        technician_id INT NOT NULL,
        date DATE NOT NULL,
        start_time TIME NOT NULL,
        end_time TIME NOT NULL,
        status ENUM('available', 'booked', 'off') NOT NULL DEFAULT 'available',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        FOREIGN KEY (technician_id) REFERENCES technicians(id) ON DELETE CASCADE,
        UNIQUE KEY unique_tech_date_time (technician_id, date, start_time)
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    `);
    console.log('schedules表创建成功');

    await connection.query(`
      CREATE TABLE IF NOT EXISTS members (
        id INT AUTO_INCREMENT PRIMARY KEY,
        name VARCHAR(50) NOT NULL,
        phone VARCHAR(20) NOT NULL UNIQUE,
        email VARCHAR(100),
        avatar VARCHAR(255),
        level ENUM('普通会员', '银卡会员', '金卡会员', '钻石会员') NOT NULL DEFAULT '普通会员',
        balance DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
        points INT NOT NULL DEFAULT 0,
        status ENUM('active', 'inactive') NOT NULL DEFAULT 'active',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    `);
    console.log('members表创建成功');

    await connection.query(`
      CREATE TABLE IF NOT EXISTS appointments (
        id INT AUTO_INCREMENT PRIMARY KEY,
        member_id INT,
        customer_name VARCHAR(50) NOT NULL,
        customer_phone VARCHAR(20) NOT NULL,
        service_id INT NOT NULL,
        technician_id INT NOT NULL,
        schedule_id INT NOT NULL,
        appointment_date DATE NOT NULL,
        appointment_time TIME NOT NULL,
        status ENUM('pending', 'confirmed', 'completed', 'cancelled', 'no_show') NOT NULL DEFAULT 'pending',
        notes TEXT,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE SET NULL,
        FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
        FOREIGN KEY (technician_id) REFERENCES technicians(id) ON DELETE CASCADE,
        FOREIGN KEY (schedule_id) REFERENCES schedules(id) ON DELETE CASCADE
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    `);
    console.log('appointments表创建成功');

    await connection.query(`
      CREATE TABLE IF NOT EXISTS consumption_records (
        id INT AUTO_INCREMENT PRIMARY KEY,
        appointment_id INT,
        member_id INT,
        customer_name VARCHAR(50) NOT NULL,
        customer_phone VARCHAR(20) NOT NULL,
        service_id INT NOT NULL,
        technician_id INT NOT NULL,
        service_name VARCHAR(100) NOT NULL,
        price DECIMAL(10, 2) NOT NULL,
        discount DECIMAL(10, 2) DEFAULT 0.00,
        actual_amount DECIMAL(10, 2) NOT NULL,
        payment_method ENUM('cash', 'wechat', 'alipay', 'card', 'balance') NOT NULL,
        points_earned INT DEFAULT 0,
        notes TEXT,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE SET NULL,
        FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE SET NULL,
        FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
        FOREIGN KEY (technician_id) REFERENCES technicians(id) ON DELETE CASCADE
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    `);
    console.log('consumption_records表创建成功');

    const [adminExists] = await connection.query('SELECT id FROM users WHERE username = ?', ['admin']);
    if (adminExists.length === 0) {
      const hashedPassword = await bcrypt.hash('admin123', 10);
      await connection.query(`
        INSERT INTO users (username, password, role, name, phone, status)
        VALUES (?, ?, 'admin', '系统管理员', '13800138000', 'active')
      `, ['admin', hashedPassword]);
      console.log('默认管理员账号创建成功: admin / admin123');
    }

    const [servicesCount] = await connection.query('SELECT COUNT(*) as count FROM services');
    if (servicesCount[0].count === 0) {
      await connection.query(`
        INSERT INTO services (name, category, description, price, duration, status) VALUES
        ('基础美甲护理', 'nail', '指甲修剪、去死皮、涂底油、涂甲油', 98.00, 45, 'active'),
        ('法式美甲', 'nail', '经典法式美甲设计', 168.00, 60, 'active'),
        ('光疗甲', 'nail', '持久光疗甲，保持3-4周', 298.00, 90, 'active'),
        ('美甲延长', 'nail', '延长指甲+基础护理', 398.00, 120, 'active'),
        ('基础嫁接睫毛', 'eyelash', '自然款嫁接，60-80根/眼', 198.00, 60, 'active'),
        ('浓密款嫁接睫毛', 'eyelash', '浓密款嫁接，100-120根/眼', 298.00, 90, 'active'),
        ('开花嫁接睫毛', 'eyelash', '开花技术，更加自然浓密', 398.00, 120, 'active'),
        ('烫睫毛', 'eyelash', '使睫毛自然卷翘', 128.00, 45, 'active')
      `);
      console.log('默认服务项目创建成功');
    }

    const [techniciansCount] = await connection.query('SELECT COUNT(*) as count FROM technicians');
    if (techniciansCount[0].count === 0) {
      await connection.query(`
        INSERT INTO technicians (name, phone, skills, status) VALUES
        ('小美', '13800000001', '["美甲", "美睫"]', 'active'),
        ('小丽', '13800000002', '["美甲"]', 'active'),
        ('小红', '13800000003', '["美睫"]', 'active'),
        ('小芳', '13800000004', '["美甲", "美睫"]', 'active')
      `);
      console.log('默认技师创建成功');
    }

    await connection.end();
    console.log('数据库初始化完成！');
    console.log('默认管理员账号: admin / admin123');

  } catch (error) {
    console.error('数据库初始化失败:', error.message);
    process.exit(1);
  }
};

createTables();
