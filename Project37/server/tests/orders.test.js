const { getRequest, createTestUser, createTestOrder, cleanupDatabase } = require('./testHelper');

describe('Order API', () => {
  afterEach(async () => {
    await cleanupDatabase();
  });

  describe('POST /api/orders', () => {
    it('should create an order for user', async () => {
      const user = await createTestUser('orderuser', 'test123');
      
      const response = await getRequest()
        .post('/api/orders')
        .set('Authorization', `Bearer ${user.token}`)
        .send({
          address: '测试收货地址',
          phone: '13800138000',
          remark: '测试订单备注'
        });
      
      expect(response.statusCode).toBe(201);
      expect(response.body.success).toBe(true);
      expect(response.body.data.order_no).toBeDefined();
    });

    it('should return 400 if address is missing', async () => {
      const user = await createTestUser('orderuser2', 'test123');
      
      const response = await getRequest()
        .post('/api/orders')
        .set('Authorization', `Bearer ${user.token}`)
        .send({
          phone: '13800138000'
        });
      
      expect(response.statusCode).toBe(400);
      expect(response.body.success).toBe(false);
    });
  });

  describe('GET /api/orders/my', () => {
    it('should return user orders', async () => {
      const user = await createTestUser('orderuser3', 'test123');
      await createTestOrder(user.id, '测试地址1');
      await createTestOrder(user.id, '测试地址2');
      
      const response = await getRequest()
        .get('/api/orders/my')
        .set('Authorization', `Bearer ${user.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.list).toBeDefined();
    });
  });

  describe('Admin Order Operations', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('adminorderuser', 'admin123', 'admin');
    });

    it('should get all orders as admin', async () => {
      const user = await createTestUser('orderuser4', 'test123');
      await createTestOrder(user.id, '测试订单地址');
      
      const response = await getRequest()
        .get('/api/orders')
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.list).toBeDefined();
    });

    it('should update order status as admin', async () => {
      const user = await createTestUser('orderuser5', 'test123');
      const order = await createTestOrder(user.id, '测试地址');
      
      const response = await getRequest()
        .put(`/api/orders/${order.id}/status`)
        .set('Authorization', `Bearer ${adminUser.token}`)
        .send({
          status: 'paid'
        });
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });
  });
});
