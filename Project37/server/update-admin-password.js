const bcrypt = require('bcryptjs');
const mysql = require('mysql2/promise');
require('dotenv').config();

async function updateAdminPassword() {
  try {
    const connection = await mysql.createConnection({
      host: process.env.DB_HOST || 'localhost',
      port: process.env.DB_PORT || 3306,
      user: process.env.DB_USER || 'root',
      password: process.env.DB_PASSWORD || 'root123456',
      database: process.env.DB_NAME || 'snack_subscription'
    });

    const password = 'admin123';
    const hashedPassword = await bcrypt.hash(password, 10);
    
    console.log('生成的密码哈希:', hashedPassword);

    const [result] = await connection.execute(
      'UPDATE users SET password = ? WHERE username = ?',
      [hashedPassword, 'admin']
    );

    if (result.affectedRows > 0) {
      console.log('管理员密码已更新成功！');
      console.log('用户名: admin');
      console.log('密码: admin123');
    } else {
      console.log('未找到管理员用户，正在创建...');
      await connection.execute(
        'INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)',
        ['admin', hashedPassword, 'admin@snack.com', 'admin']
      );
      console.log('管理员用户已创建成功！');
      console.log('用户名: admin');
      console.log('密码: admin123');
    }

    await connection.end();
  } catch (error) {
    console.error('更新管理员密码失败:', error.message);
    process.exit(1);
  }
}

updateAdminPassword();
