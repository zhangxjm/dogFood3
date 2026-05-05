const { getRequest, createTestUser, cleanupDatabase } = require('./testHelper');

describe('Auth API', () => {
  afterEach(async () => {
    await cleanupDatabase();
  });

  describe('POST /api/auth/register', () => {
    it('should register a new user successfully', async () => {
      const response = await getRequest()
        .post('/api/auth/register')
        .send({
          username: 'newuser',
          password: 'test123',
          email: 'newuser@test.com'
        });
      
      expect(response.statusCode).toBe(201);
      expect(response.body.success).toBe(true);
      expect(response.body.data.username).toBe('newuser');
    });

    it('should return 400 if username already exists', async () => {
      await createTestUser('existinguser', 'test123');
      
      const response = await getRequest()
        .post('/api/auth/register')
        .send({
          username: 'existinguser',
          password: 'test123'
        });
      
      expect(response.statusCode).toBe(400);
      expect(response.body.success).toBe(false);
      expect(response.body.message).toContain('存在');
    });

    it('should return 400 if username is missing', async () => {
      const response = await getRequest()
        .post('/api/auth/register')
        .send({
          password: 'test123'
        });
      
      expect(response.statusCode).toBe(400);
      expect(response.body.success).toBe(false);
    });
  });

  describe('POST /api/auth/login', () => {
    it('should login successfully with correct credentials', async () => {
      await createTestUser('loginuser', 'test123');
      
      const response = await getRequest()
        .post('/api/auth/login')
        .send({
          username: 'loginuser',
          password: 'test123'
        });
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.token).toBeDefined();
      expect(response.body.data.user.username).toBe('loginuser');
    });

    it('should return 401 with incorrect password', async () => {
      await createTestUser('wrongpassuser', 'test123');
      
      const response = await getRequest()
        .post('/api/auth/login')
        .send({
          username: 'wrongpassuser',
          password: 'wrongpassword'
        });
      
      expect(response.statusCode).toBe(401);
      expect(response.body.success).toBe(false);
    });

    it('should return 401 with non-existent username', async () => {
      const response = await getRequest()
        .post('/api/auth/login')
        .send({
          username: 'nonexistentuser',
          password: 'test123'
        });
      
      expect(response.statusCode).toBe(401);
      expect(response.body.success).toBe(false);
    });
  });

  describe('GET /api/auth/profile', () => {
    it('should return user profile with valid token', async () => {
      const user = await createTestUser('profileuser', 'test123');
      
      const response = await getRequest()
        .get('/api/auth/profile')
        .set('Authorization', `Bearer ${user.token}`);
      
      expect(response.statusCode).toBe(200);
      expect(response.body.success).toBe(true);
      expect(response.body.data.username).toBe('profileuser');
    });

    it('should return 401 without token', async () => {
      const response = await getRequest().get('/api/auth/profile');
      
      expect(response.statusCode).toBe(401);
      expect(response.body.success).toBe(false);
    });

    it('should return 401 with invalid token', async () => {
      const response = await getRequest()
        .get('/api/auth/profile')
        .set('Authorization', 'Bearer invalidtoken');
      
      expect(response.statusCode).toBe(401);
      expect(response.body.success).toBe(false);
    });
  });
});
