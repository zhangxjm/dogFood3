const { getRequest, createTestUser, createTestPackage, cleanupDatabase } = require('./testHelper');

describe('Package API', () => {
  afterEach(async () => {
    await cleanupDatabase();
  });

  describe('GET /api/packages', () => {
    it('should return list of packages', async () => {
      await createTestPackage('套餐1', 99.00, 30);
      await createTestPackage('套餐2', 199.00, 90);
      
      const response = await getRequest().get('/api/packages');
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(Array.isArray(response.body.data)).toBe(true);
      expect(response.body.data.length).toBeGreaterThanOrEqual(2);
    });

    it('should filter packages by status', async () => {
      const response = await getRequest().get('/api/packages?status=active');
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });
  });

  describe('GET /api/packages/:id', () => {
    it('should return package by id', async () => {
      const pkg = await createTestPackage('测试套餐详情', 150.00, 60);
      
      const response = await getRequest().get(`/api/packages/${pkg.id}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.name).toBe('测试套餐详情');
      expect(parseFloat(response.body.data.price)).toBe(150.00);
    });

    it('should return 404 for non-existent package', async () => {
      const response = await getRequest().get('/api/packages/99999');
      
      expect(response.statusCode).toBe(404);
      expect(response.body.success).toBe(false);
    });
  });

  describe('Admin Package Operations', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('adminuser', 'admin123', 'admin');
    });

    it('should create a package as admin', async () => {
      const response = await getRequest()
        .post('/api/packages')
        .set('Authorization', `Bearer ${adminUser.token}`)
        .send({
          name: '新建测试套餐',
          description: '测试描述',
          price: 299.00,
          duration: 180
        });
      
      expect(response.statusCode).toBe(201);
      expect(response.body.success).toBe(true);
      expect(response.body.data.name).toBe('新建测试套餐');
    });

    it('should update a package as admin', async () => {
      const pkg = await createTestPackage('待更新套餐', 100.00, 30);
      
      const response = await getRequest()
        .put(`/api/packages/${pkg.id}`)
        .set('Authorization', `Bearer ${adminUser.token}`)
        .send({
          name: '已更新套餐',
          description: '更新后的描述',
          price: 150.00,
          duration: 60
        });
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });

    it('should delete a package as admin', async () => {
      const pkg = await createTestPackage('待删除套餐', 100.00, 30);
      
      const response = await getRequest()
        .delete(`/api/packages/${pkg.id}`)
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });

    it('should return 403 for non-admin user creating package', async () => {
      const regularUser = await createTestUser('regularuser', 'test123', 'user');
      
      const response = await getRequest()
        .post('/api/packages')
        .set('Authorization', `Bearer ${regularUser.token}`)
        .send({
          name: '测试套餐',
          price: 99.00,
          duration: 30
        });
      
      expect(response.statusCode).toBe(403);
      expect(response.body.success).toBe(false);
    });
  });
});
