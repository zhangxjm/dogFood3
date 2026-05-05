const { getRequest, createTestUser, createTestPackage, createTestSubscription, createTestOrder, cleanupDatabase } = require('./testHelper');

describe('Stats API', () => {
  afterEach(async () => {
    await cleanupDatabase();
  });

  describe('GET /api/stats/dashboard', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('statsadmin', 'admin123', 'admin');
    });

    it('should return dashboard stats as admin', async () => {
      const user = await createTestUser('statsuser', 'test123');
      const pkg = await createTestPackage('统计测试套餐', 99.00, 30);
      await createTestSubscription(user.id, pkg.id);
      await createTestOrder(user.id, '测试地址');
      
      const response = await getRequest()
        .get('/api/stats/dashboard')
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.userCount).toBeDefined();
      expect(response.body.data.orderCount).toBeDefined();
      expect(response.body.data.activeSubscriptions).toBeDefined();
      expect(response.body.data.totalRevenue).toBeDefined();
    });

    it('should return 403 for non-admin user', async () => {
      const regularUser = await createTestUser('regularstatsuser', 'test123', 'user');
      
      const response = await getRequest()
        .get('/api/stats/dashboard')
        .set('Authorization', `Bearer ${regularUser.token}`);
      
      expect(response.statusCode).toBe(403);
      expect(response.body.success).toBe(false);
    });
  });

  describe('GET /api/stats/orders', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('statsadmin2', 'admin123', 'admin');
    });

    it('should return order stats as admin', async () => {
      const response = await getRequest()
        .get('/api/stats/orders')
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(Array.isArray(response.body.data)).toBe(true);
    });
  });

  describe('GET /api/stats/subscriptions', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('statsadmin3', 'admin123', 'admin');
    });

    it('should return subscription stats as admin', async () => {
      const response = await getRequest()
        .get('/api/stats/subscriptions')
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.statusStats).toBeDefined();
      expect(response.body.data.packageStats).toBeDefined();
    });
  });
});
