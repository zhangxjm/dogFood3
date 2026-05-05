const { getRequest, createTestUser, cleanupDatabase, db } = require('./testHelper');

describe('Snack API', () => {
  afterEach(async () => {
    await cleanupDatabase();
  });

  describe('GET /api/snacks', () => {
    it('should return list of snacks', async () => {
      await db.query(
        'INSERT INTO snacks (name, description, price, stock, category, status) VALUES (?, ?, ?, ?, ?, ?)',
        ['测试零食1', '描述1', 25.00, 100, '分类1', 'active']
      );
      await db.query(
        'INSERT INTO snacks (name, description, price, stock, category, status) VALUES (?, ?, ?, ?, ?, ?)',
        ['测试零食2', '描述2', 35.00, 50, '分类2', 'active']
      );
      
      const response = await getRequest().get('/api/snacks');
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.list).toBeDefined();
    });

    it('should return snack categories', async () => {
      await db.query(
        'INSERT INTO snacks (name, price, category, status) VALUES (?, ?, ?, ?)',
        ['测试零食', 25.00, '测试分类', 'active']
      );
      
      const response = await getRequest().get('/api/snacks/categories');
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(Array.isArray(response.body.data)).toBe(true);
    });
  });

  describe('GET /api/snacks/:id', () => {
    it('should return snack by id', async () => {
      const [result] = await db.query(
        'INSERT INTO snacks (name, description, price, stock, category, status) VALUES (?, ?, ?, ?, ?, ?)',
        ['测试零食详情', '详细描述', 25.00, 100, '测试分类', 'active']
      );
      
      const response = await getRequest().get(`/api/snacks/${result.insertId}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.name).toBe('测试零食详情');
    });

    it('should return 404 for non-existent snack', async () => {
      const response = await getRequest().get('/api/snacks/99999');
      
      expect(response.statusCode).toBe(404);
      expect(response.body.success).toBe(false);
    });
  });

  describe('Admin Snack Operations', () => {
    let adminUser;

    beforeEach(async () => {
      adminUser = await createTestUser('snackadmin', 'admin123', 'admin');
    });

    it('should create a snack as admin', async () => {
      const response = await getRequest()
        .post('/api/snacks')
        .set('Authorization', `Bearer ${adminUser.token}`)
        .send({
          name: '新建零食',
          description: '新建零食描述',
          price: 45.00,
          stock: 200,
          category: '新建分类'
        });
      
      expect(response.statusCode).toBe(201);
      expect(response.body.success).toBe(true);
    });

    it('should update a snack as admin', async () => {
      const [result] = await db.query(
        'INSERT INTO snacks (name, price, status) VALUES (?, ?, ?)',
        ['待更新零食', 30.00, 'active']
      );
      
      const response = await getRequest()
        .put(`/api/snacks/${result.insertId}`)
        .set('Authorization', `Bearer ${adminUser.token}`)
        .send({
          name: '已更新零食',
          price: 50.00
        });
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });

    it('should delete a snack as admin', async () => {
      const [result] = await db.query(
        'INSERT INTO snacks (name, price, status) VALUES (?, ?, ?)',
        ['待删除零食', 30.00, 'active']
      );
      
      const response = await getRequest()
        .delete(`/api/snacks/${result.insertId}`)
        .set('Authorization', `Bearer ${adminUser.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
    });
  });
});
