const mysql = require('mysql2/promise');
require('dotenv').config();

async function testConnection() {
  console.log('=== 数据库连接测试 ===');
  console.log('配置信息:');
  console.log('  DB_HOST:', process.env.DB_HOST);
  console.log('  DB_PORT:', process.env.DB_PORT);
  console.log('  DB_USER:', process.env.DB_USER);
  console.log('  DB_NAME:', process.env.DB_NAME);
  console.log('  密码已读取:', !!process.env.DB_PASSWORD);
  
  try {
    const connection = await mysql.createConnection({
      host: process.env.DB_HOST,
      port: process.env.DB_PORT,
      user: process.env.DB_USER,
      password: process.env.DB_PASSWORD,
      database: process.env.DB_NAME
    });
    
    console.log('\n✅ 数据库连接成功！');
    
    // 测试查询
    const [tables] = await connection.execute('SHOW TABLES');
    console.log('\n数据库中的表:');
    tables.forEach(t => {
      console.log('  -', Object.values(t)[0]);
    });
    
    // 检查分类表
    const [categories] = await connection.execute('SELECT * FROM categories');
    console.log('\n分类数据:');
    categories.forEach(c => {
      console.log(`  ID: ${c.id}, 名称: ${c.name}`);
    });
    
    // 检查用户表
    const [users] = await connection.execute('SELECT id, username, role, status FROM users');
    console.log('\n用户数据:');
    users.forEach(u => {
      console.log(`  ID: ${u.id}, 用户名: ${u.username}, 角色: ${u.role}, 状态: ${u.status}`);
    });
    
    await connection.end();
    console.log('\n✅ 所有测试通过！');
    
  } catch (error) {
    console.error('\n❌ 数据库连接失败:');
    console.error('  错误类型:', error.constructor.name);
    console.error('  错误信息:', error.message);
    console.error('  错误代码:', error.code);
    
    if (error.code === 'ER_ACCESS_DENIED_ERROR') {
      console.error('\n提示: 用户名或密码错误');
    } else if (error.code === 'ER_BAD_DB_ERROR') {
      console.error('\n提示: 数据库不存在');
    } else if (error.code === 'ECONNREFUSED') {
      console.error('\n提示: 无法连接到数据库服务器，请检查MySQL是否运行');
    }
  }
}

testConnection();
