const express = require('express');
const cors = require('cors');
const bcrypt = require('bcryptjs');
const pool = require('./config/database');
require('dotenv').config();

const authRoutes = require('./routes/auth');
const serviceRoutes = require('./routes/services');
const technicianRoutes = require('./routes/technicians');
const scheduleRoutes = require('./routes/schedules');
const memberRoutes = require('./routes/members');
const appointmentRoutes = require('./routes/appointments');
const consumptionRoutes = require('./routes/consumptions');
const statisticsRoutes = require('./routes/statistics');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors({
  origin: true,
  credentials: true,
  methods: ['GET', 'POST', 'PUT', 'DELETE', 'OPTIONS', 'PATCH'],
  allowedHeaders: ['Content-Type', 'Authorization', 'X-Requested-With']
}));

app.use(express.json());
app.use(express.urlencoded({ extended: true }));

app.get('/api/health', (req, res) => {
  res.json({
    success: true,
    message: '美甲美睫预约管理系统 - 后端服务运行正常',
    timestamp: new Date().toISOString()
  });
});

app.use('/api/auth', authRoutes);
app.use('/api/services', serviceRoutes);
app.use('/api/technicians', technicianRoutes);
app.use('/api/schedules', scheduleRoutes);
app.use('/api/members', memberRoutes);
app.use('/api/appointments', appointmentRoutes);
app.use('/api/consumptions', consumptionRoutes);
app.use('/api/statistics', statisticsRoutes);

app.use((err, req, res, next) => {
  console.error('错误:', err);
  
  if (err.name === 'ValidationError') {
    return res.status(400).json({
      success: false,
      message: '数据验证失败',
      errors: err.errors
    });
  }

  if (err.code === 'ER_DUP_ENTRY') {
    return res.status(400).json({
      success: false,
      message: '数据已存在，请勿重复添加'
    });
  }

  if (err.code === 'ER_NO_REFERENCED_ROW_2') {
    return res.status(400).json({
      success: false,
      message: '关联数据不存在'
    });
  }

  res.status(500).json({
    success: false,
    message: '服务器内部错误',
    error: process.env.NODE_ENV === 'development' ? err.message : undefined
  });
});

app.use('*', (req, res) => {
  res.status(404).json({
    success: false,
    message: '请求的资源不存在'
  });
});

const initAdminUser = async () => {
  try {
    console.log('正在检查管理员用户...');
    
    const [existingUsers] = await pool.query(
      'SELECT * FROM users WHERE username = ?',
      ['admin']
    );
    
    if (existingUsers.length === 0) {
      const hashedPassword = await bcrypt.hash('admin123', 10);
      
      await pool.query(
        `INSERT INTO users (username, password, role, name, phone, status)
         VALUES (?, ?, 'admin', '系统管理员', '13800138000', 'active')`,
        ['admin', hashedPassword]
      );
      
      console.log('✅ 默认管理员用户创建成功');
      console.log('   用户名: admin');
      console.log('   密码: admin123');
    } else {
      console.log('✅ 管理员用户已存在');
    }
    
  } catch (error) {
    console.error('❌ 初始化管理员用户失败:', error.message);
    console.log('请确保数据库连接正常，或手动创建管理员用户');
  }
};

const startServer = async () => {
  try {
    await initAdminUser();
  } catch (error) {
    console.log('数据库可能尚未准备好，跳过管理员初始化');
  }
  
  app.listen(PORT, () => {
    console.log(`========================================`);
    console.log(`  美甲美睫预约管理系统 - 后端服务`);
    console.log(`========================================`);
    console.log(`服务已启动，运行在端口: ${PORT}`);
    console.log(`API 地址: http://localhost:${PORT}/api`);
    console.log(`健康检查: http://localhost:${PORT}/api/health`);
    console.log(`========================================`);
    console.log(`默认管理员账号: admin`);
    console.log(`默认管理员密码: admin123`);
    console.log(`========================================`);
  });
};

startServer();

module.exports = app;
