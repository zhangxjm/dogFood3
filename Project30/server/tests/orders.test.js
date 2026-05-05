const request = require('supertest');
const express = require('express');
const cors = require('cors');
const jwt = require('jsonwebtoken');
const { createTestUser, createTestOrder, clearTestDatabase } = require('./helpers/testSetup');

if (process.env.NODE_ENV === 'test') {
  require('dotenv').config({ path: '.env.test' });
} else {
  require('dotenv').config();
}

const authRoutes = require('../routes/auth');
const orderRoutes = require('../routes/orders');
const categoryRoutes = require('../routes/categories');
const { auth } = require('../middleware/auth');

const app = express();
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

app.use('/api/auth', authRoutes);
app.use('/api/categories', categoryRoutes);
app.use('/api/orders', orderRoutes);

app.use((err, req, res, next) => {
  res.status(err.statusCode || 500).json({
    status: err.statusCode ? 'fail' : 'error',
    message: err.message
  });
});

function generateToken(user) {
  return jwt.sign(
    { userId: user.id, username: user.username, role: user.role },
    process.env.JWT_SECRET,
    { expiresIn: '1h' }
  );
}

describe('Order API', () => {
  let publisher;
  let runner;
  let publisherToken;
  let runnerToken;

  beforeAll(async () => {
    await clearTestDatabase();
    
    publisher = await createTestUser({
      username: 'publisher_test',
      email: 'publisher@test.com',
      password: 'test123456'
    });
    
    runner = await createTestUser({
      username: 'runner_test',
      email: 'runner@test.com',
      password: 'test123456'
    });
    
    publisherToken = generateToken(publisher);
    runnerToken = generateToken(runner);
  });

  describe('POST /api/orders', () => {
    it('should create a new order with authentication', async () => {
      const response = await request(app)
        .post('/api/orders')
        .set('Authorization', `Bearer ${publisherToken}`)
        .send({
          title: '测试订单 - 代取快递',
          description: '请帮忙到南门菜鸟驿站取快递，送到宿舍A栋101',
          reward: 15.00,
          category_id: 1,
          location_pickup: '南门菜鸟驿站',
          location_dropoff: '宿舍A栋101',
          contact_name: '测试用户',
          contact_phone: '13800138000'
        });

      expect(response.statusCode).toBe(201);
      expect(response.body.message).toBe('订单发布成功');
      expect(response.body.orderId).toBeDefined();
    });

    it('should return 401 without authentication', async () => {
      const response = await request(app)
        .post('/api/orders')
        .send({
          title: '测试订单',
          description: '测试描述',
          reward: 10.00,
          category_id: 1
        });

      expect(response.statusCode).toBe(401);
    });

    it('should return 400 for invalid input', async () => {
      const response = await request(app)
        .post('/api/orders')
        .set('Authorization', `Bearer ${publisherToken}`)
        .send({
          title: '',
          description: '',
          reward: -10.00,
          category_id: 9999
        });

      expect(response.statusCode).toBe(400);
    });
  });

  describe('GET /api/orders', () => {
    let testOrder;

    beforeAll(async () => {
      testOrder = await createTestOrder(publisher.id, {
        title: '列表测试订单',
        description: '用于测试订单列表的订单',
        reward: 20.00
      });
    });

    it('should get orders list with authentication', async () => {
      const response = await request(app)
        .get('/api/orders')
        .set('Authorization', `Bearer ${publisherToken}`);

      expect(response.statusCode).toBe(200);
      expect(response.body.orders).toBeDefined();
      expect(response.body.pagination).toBeDefined();
    });

    it('should return 401 without authentication', async () => {
      const response = await request(app).get('/api/orders');
      expect(response.statusCode).toBe(401);
    });

    it('should support pagination', async () => {
      const response = await request(app)
        .get('/api/orders?page=1&limit=5')
        .set('Authorization', `Bearer ${publisherToken}`);

      expect(response.statusCode).toBe(200);
      expect(response.body.pagination.page).toBe(1);
      expect(response.body.pagination.limit).toBe(5);
    });
  });

  describe('POST /api/orders/:id/take', () => {
    let availableOrder;

    beforeAll(async () => {
      availableOrder = await createTestOrder(publisher.id, {
        title: '可接单测试订单',
        description: '这是一个可以被接单的测试订单',
        reward: 25.00,
        status: 'published'
      });
    });

    it('should allow runner to take an available order', async () => {
      const response = await request(app)
        .post(`/api/orders/${availableOrder.id}/take`)
        .set('Authorization', `Bearer ${runnerToken}`);

      expect(response.statusCode).toBe(200);
      expect(response.body.message).toBe('接单成功');
    });

    it('should not allow user to take their own order', async () => {
      const ownOrder = await createTestOrder(publisher.id, {
        title: '自己的订单',
        reward: 10.00
      });

      const response = await request(app)
        .post(`/api/orders/${ownOrder.id}/take`)
        .set('Authorization', `Bearer ${publisherToken}`);

      expect(response.statusCode).toBe(400);
      expect(response.body.message).toBe('不能接自己发布的订单');
    });

    it('should return 404 for non-existent order', async () => {
      const response = await request(app)
        .post('/api/orders/999999/take')
        .set('Authorization', `Bearer ${runnerToken}`);

      expect(response.statusCode).toBe(404);
    });
  });

  describe('GET /api/orders/:id', () => {
    let testOrder;

    beforeAll(async () => {
      testOrder = await createTestOrder(publisher.id, {
        title: '详情测试订单',
        description: '用于测试订单详情的订单',
        reward: 30.00
      });
    });

    it('should get order detail with authentication', async () => {
      const response = await request(app)
        .get(`/api/orders/${testOrder.id}`)
        .set('Authorization', `Bearer ${publisherToken}`);

      expect(response.statusCode).toBe(200);
      expect(response.body.order).toBeDefined();
      expect(response.body.order.id).toBe(testOrder.id);
    });

    it('should return 401 without authentication', async () => {
      const response = await request(app).get(`/api/orders/${testOrder.id}`);
      expect(response.statusCode).toBe(401);
    });

    it('should return 404 for non-existent order', async () => {
      const response = await request(app)
        .get('/api/orders/999999')
        .set('Authorization', `Bearer ${publisherToken}`);

      expect(response.statusCode).toBe(404);
    });
  });
});
