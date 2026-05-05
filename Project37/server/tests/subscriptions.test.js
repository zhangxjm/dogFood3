const { getRequest, createTestUser, createTestPackage, createTestSubscription, cleanupDatabase } = require('./testHelper');

describe('Subscription API', () => {
  afterEach(async () => {
    await cleanupDatabase();
  });

  describe('POST /api/subscriptions', () => {
    it('should create a subscription for user', async () => {
      const user = await createTestUser('subuser', 'test123');
      const pkg = await createTestPackage('订阅套餐', 99.00, 30);
      
      const response = await getRequest()
        .post('/api/subscriptions')
        .set('Authorization', `Bearer ${user.token}`)
        .send({
          packageId: pkg.id
        });
      
      expect(response.statusCode).toBe(201);
      expect(response.body.success).toBe(true);
      expect(response.body.data.package_id).toBe(pkg.id);
    });

    it('should return 400 for invalid package id', async () => {
      const user = await createTestUser('subuser2', 'test123');
      
      const response = await getRequest()
        .post('/api/subscriptions')
        .set('Authorization', `Bearer ${user.token}`)
        .send({
          packageId: 99999
        });
      
      expect(response.statusCode).toBe(404);
      expect(response.body.success).toBe(false);
    });
  });

  describe('GET /api/subscriptions/my', () => {
    it('should return user subscriptions', async () => {
      const user = await createTestUser('subuser3', 'test123');
      const pkg = await createTestPackage('我的订阅套餐', 99.00, 30);
      await createTestSubscription(user.id, pkg.id);
      
      const response = await getRequest()
        .get('/api/subscriptions/my')
        .set('Authorization', `Bearer ${user.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(Array.isArray(response.body.data)).toBe(true);
    });
  });

  describe('Admin Subscription Operations', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('adminsubuser', 'admin123', 'admin');
    });

    it('should get all subscriptions as admin', async () => {
      const user = await createTestUser('subuser4', 'test123');
      const pkg = await createTestPackage('管理员测试套餐', 99.00, 30);
      await createTestSubscription(user.id, pkg.id);
      
      const response = await getRequest()
        .get('/api/subscriptions')
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.list).toBeDefined();
    });
  });
});
