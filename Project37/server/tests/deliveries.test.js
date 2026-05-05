const { getRequest, createTestUser, createTestOrder, cleanupDatabase, db } = require('./testHelper');

describe('Delivery API', () => {
  afterEach(async () => {
    await cleanupDatabase();
  });

  describe('Admin Delivery Operations', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('deliveryadmin', 'admin123', 'admin');
    });

    it('should get delivery list as admin', async () => {
      const user = await createTestUser('deliveryuser', 'test123');
      const order = await createTestOrder(user.id, '测试地址');
      
      await db.query(
        'INSERT INTO deliveries (order_id, status, address) VALUES (?, ?, ?)',
        [order.id, 'pending', '测试配送地址']
      );
      
      const response = await getRequest()
        .get('/api/deliveries')
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.list).toBeDefined();
    });

    it('should create a delivery as admin', async () => {
      const user = await createTestUser('deliveryuser2', 'test123');
      const order = await createTestOrder(user.id, '测试订单地址');
      
      const response = await getRequest()
        .post('/api/deliveries')
        .set('Authorization', `Bearer ${adminUser.token}`)
        .send({
          orderId: order.id,
          deliveryCompany: '测试快递公司',
          trackingNo: 'TEST123456',
          address: '测试配送地址'
        });
      
      expect(response.statusCode).toBe(201);
      expect(response.body.success).toBe(true);
    });

    it('should get delivery by id as admin', async () => {
      const user = await createTestUser('deliveryuser3', 'test123');
      const order = await createTestOrder(user.id, '测试地址');
      
      const [result] = await db.query(
        'INSERT INTO deliveries (order_id, status, address) VALUES (?, ?, ?)',
        [order.id, 'pending', '测试配送地址']
      );
      
      const response = await getRequest()
        .get(`/api/deliveries/${result.insertId}`)
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });

    it('should update a delivery as admin', async () => {
      const user = await createTestUser('deliveryuser4', 'test123');
      const order = await createTestOrder(user.id, '测试地址');
      
      const [result] = await db.query(
        'INSERT INTO deliveries (order_id, status, address) VALUES (?, ?, ?)',
        [order.id, 'pending', '测试配送地址']
      );
      
      const response = await getRequest()
        .put(`/api/deliveries/${result.insertId}`)
        .set('Authorization', `Bearer ${adminUser.token}`)
        .send({
          status: 'shipped',
          deliveryCompany: '顺丰速运',
          trackingNo: 'SF1234567890'
        });
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });

    it('should delete a delivery as admin', async () => {
      const user = await createTestUser('deliveryuser5', 'test123');
      const order = await createTestOrder(user.id, '测试地址');
      
      const [result] = await db.query(
        'INSERT INTO deliveries (order_id, status, address) VALUES (?, ?, ?)',
        [order.id, 'pending', '测试配送地址']
      );
      
      const response = await getRequest()
        .delete(`/api/deliveries/${result.insertId}`)
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });
  });
});
