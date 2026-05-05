const bcrypt = require('bcryptjs');
const mysql = require('mysql2/promise');
require('dotenv').config();

async function updatePasswords() {
  const connection = await mysql.createConnection({
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_NAME
  });

  try {
    // 生成密码哈希
    const adminPassword = 'admin123';
    const userPassword = '123456';
    
    const adminHash = await bcrypt.hash(adminPassword, 10);
    const userHash = await bcrypt.hash(userPassword, 10);

    console.log('Admin password hash:', adminHash);
    console.log('User password hash:', userHash);

    // 更新数据库中的密码
    await connection.execute(
      'UPDATE users SET password = ? WHERE username = ?',
      [adminHash, 'admin']
    );
    console.log('Updated admin password');

    await connection.execute(
      'UPDATE users SET password = ? WHERE username = ?',
      [userHash, 'student1']
    );
    console.log('Updated student1 password');

    await connection.execute(
      'UPDATE users SET password = ? WHERE username = ?',
      [userHash, 'student2']
    );
    console.log('Updated student2 password');

    console.log('\nAll passwords updated successfully!');
    console.log('\nDefault accounts:');
    console.log('  Admin:    username=admin,    password=admin123');
    console.log('  Student1: username=student1, password=123456');
    console.log('  Student2: username=student2, password=123456');

  } finally {
    await connection.end();
  }
}

updatePasswords().catch(console.error);
