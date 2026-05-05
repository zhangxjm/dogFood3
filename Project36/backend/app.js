const express = require('express');
const cors = require('cors');
const path = require('path');
require('dotenv').config();

const authRoutes = require('./routes/auth');
const studioRoutes = require('./routes/studios');
const teacherRoutes = require('./routes/teachers');
const studentRoutes = require('./routes/students');
const courseRoutes = require('./routes/courses');
const bookingRoutes = require('./routes/bookings');
const checkInRoutes = require('./routes/checkins');
const artworkRoutes = require('./routes/artworks');
const statsRoutes = require('./routes/stats');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors({
  origin: ['http://localhost:5173', 'http://127.0.0.1:5173'],
  credentials: true,
  methods: ['GET', 'POST', 'PUT', 'DELETE', 'OPTIONS'],
  allowedHeaders: ['Content-Type', 'Authorization']
}));

app.use(express.json());
app.use(express.urlencoded({ extended: true }));

app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

app.use('/api/auth', authRoutes);
app.use('/api/studios', studioRoutes);
app.use('/api/teachers', teacherRoutes);
app.use('/api/students', studentRoutes);
app.use('/api/courses', courseRoutes);
app.use('/api/bookings', bookingRoutes);
app.use('/api/checkins', checkInRoutes);
app.use('/api/artworks', artworkRoutes);
app.use('/api/stats', statsRoutes);

app.get('/api/health', (req, res) => {
  res.json({
    success: true,
    message: '美术画室预约管理系统后端服务运行正常',
    timestamp: new Date().toISOString()
  });
});

app.use((err, req, res, next) => {
  console.error('Error:', err.message);
  
  if (err.message.includes('只支持图片格式')) {
    return res.status(400).json({
      success: false,
      message: err.message
    });
  }

  if (err.message.includes('File too large')) {
    return res.status(400).json({
      success: false,
      message: '文件大小不能超过10MB'
    });
  }

  res.status(500).json({
    success: false,
    message: '服务器内部错误'
  });
});

app.use((req, res) => {
  res.status(404).json({
    success: false,
    message: '请求的资源不存在'
  });
});

app.listen(PORT, () => {
  console.log(`美术画室预约管理系统后端服务已启动`);
  console.log(`服务地址: http://localhost:${PORT}`);
  console.log(`API文档: http://localhost:${PORT}/api/health`);
});

module.exports = app;
