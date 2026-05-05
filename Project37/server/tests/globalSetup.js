require('dotenv').config({ path: '.env.test' });
const { setupTestDatabase } = require('./setup');
const http = require('http');

let server = null;

module.exports = async () => {
  console.log('设置测试数据库...');
  await setupTestDatabase();
  console.log('测试数据库设置完成');
  
  console.log('启动测试服务器...');
  
  const app = require('../app');
  const PORT = process.env.PORT || 3002;
  
  return new Promise((resolve) => {
    server = http.createServer(app);
    server.listen(PORT, () => {
      console.log(`测试服务器已启动，端口: ${PORT}`);
      global.__TEST_SERVER__ = server;
      resolve();
    });
  });
};
