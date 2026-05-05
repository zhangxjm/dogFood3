const mysql = require('mysql2/promise');
require('dotenv').config();
const fs = require('fs');
const path = require('path');

async function initDatabase() {
  try {
    const connection = await mysql.createConnection({
      host: process.env.DB_HOST || 'localhost',
      port: process.env.DB_PORT || 3306,
      user: process.env.DB_USER || 'root',
      password: process.env.DB_PASSWORD || 'root123456',
      multipleStatements: true
    });

    console.log('正在连接数据库...');

    const dbName = process.env.DB_NAME || 'snack_subscription';
    
    await connection.query(`CREATE DATABASE IF NOT EXISTS \`${dbName}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`);
    await connection.query(`USE \`${dbName}\``);
    
    console.log(`数据库 ${dbName} 已创建或已存在`);

    const sqlPath = path.join(__dirname, 'init.sql');
    const sqlContent = fs.readFileSync(sqlPath, 'utf8');
    
    console.log('正在执行数据库初始化脚本...');
    await connection.query(sqlContent);
    
    console.log('数据库初始化完成！');
    console.log('默认管理员账号: admin');
    console.log('默认密码: admin123');
    
    await connection.end();
    console.log('数据库连接已关闭');
  } catch (error) {
    console.error('数据库初始化失败:', error.message);
    console.error('请确保MySQL服务已启动，并且连接参数正确');
    process.exit(1);
  }
}

initDatabase();
