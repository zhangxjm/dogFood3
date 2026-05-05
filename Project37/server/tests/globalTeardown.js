require('dotenv').config({ path: '.env.test' });
const { cleanupTestDatabase } = require('./setup');
const db = require('../config/database');

module.exports = async () => {
  console.log('关闭数据库连接...');
  try {
    await db.end();
    console.log('数据库连接已关闭');
  } catch (error) {
    console.error('关闭数据库连接失败:', error.message);
  }
  
  console.log('关闭测试服务器...');
  if (global.__TEST_SERVER__) {
    await new Promise((resolve) => {
      global.__TEST_SERVER__.close(() => {
        console.log('测试服务器已关闭');
        resolve();
      });
    });
  }
  
  console.log('清理测试数据库...');
  await cleanupTestDatabase();
  console.log('测试数据库清理完成');
};
