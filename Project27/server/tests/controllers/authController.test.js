const sinon = require('sinon');
const bcrypt = require('bcryptjs');

jest.mock('../../config/database');

const pool = require('../../config/database');
const authController = require('../../controllers/authController');

const mockUsers = [
  {
    id: 1,
    username: 'admin',
    password: bcrypt.hashSync('admin123', 10),
    role: 'admin',
    name: '系统管理员',
    phone: '13800138000',
    email: 'admin@example.com',
    status: 'active'
  },
  {
    id: 2,
    username: 'employee',
    password: bcrypt.hashSync('123456', 10),
    role: 'employee',
    name: '普通员工',
    phone: '13800000001',
    email: 'employee@example.com',
    status: 'active'
  }
];

let mockReq, mockRes, mockNext;

describe('Auth Controller', () => {
  beforeEach(() => {
    pool.__reset();
    
    mockReq = {
      body: {},
      params: {},
      query: {},
      user: null
    };
    
    mockRes = {
      json: sinon.stub(),
      status: sinon.stub().returnsThis(),
      send: sinon.stub()
    };
    
    mockNext = sinon.stub();
  });

  describe('login', () => {
    it('should return 400 when username or password is missing', async () => {
      mockReq.body = { username: '' };
      
      await authController.login(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 400);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '用户名和密码不能为空'
      }));
    });

    it('should return 401 when user is not found', async () => {
      mockReq.body = { username: 'nonexistent', password: 'password' };
      
      pool.__setMockResult([[]]);
      
      await authController.login(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 401);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '用户名或密码错误'
      }));
    });

    it('should return 403 when user is inactive', async () => {
      const inactiveUser = { ...mockUsers[0], status: 'inactive' };
      
      mockReq.body = { username: 'admin', password: 'admin123' };
      
      pool.__setMockResult([[inactiveUser]]);
      
      await authController.login(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 403);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '该账号已被禁用，请联系管理员'
      }));
    });

    it('should return 401 when password is incorrect', async () => {
      mockReq.body = { username: 'admin', password: 'wrongpassword' };
      
      pool.__setMockResult([[mockUsers[0]]]);
      
      await authController.login(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 401);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '用户名或密码错误'
      }));
    });

    it('should return 200 and token when login is successful', async () => {
      mockReq.body = { username: 'admin', password: 'admin123' };
      
      pool.__setMockResult([[mockUsers[0]]]);
      
      await authController.login(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        message: '登录成功',
        data: sinon.match({
          token: sinon.match.string,
          user: sinon.match({
            id: mockUsers[0].id,
            username: mockUsers[0].username,
            name: mockUsers[0].name,
            role: mockUsers[0].role
          })
        })
      }));
    });
  });

  describe('getProfile', () => {
    it('should return 404 when user is not found', async () => {
      mockReq.user = { id: 999 };
      
      pool.__setMockResult([[]]);
      
      await authController.getProfile(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 404);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '用户不存在'
      }));
    });

    it('should return user profile when found', async () => {
      mockReq.user = { id: 1 };
      
      const safeUser = { ...mockUsers[0] };
      delete safeUser.password;
      
      pool.__setMockResult([[safeUser]]);
      
      await authController.getProfile(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        data: sinon.match({
          id: mockUsers[0].id,
          username: mockUsers[0].username,
          name: mockUsers[0].name,
          role: mockUsers[0].role
        })
      }));
    });
  });

  describe('changePassword', () => {
    it('should return 400 when oldPassword or newPassword is missing', async () => {
      mockReq.user = { id: 1 };
      mockReq.body = { oldPassword: '' };
      
      await authController.changePassword(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 400);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '旧密码和新密码不能为空'
      }));
    });

    it('should return 400 when newPassword is less than 6 characters', async () => {
      mockReq.user = { id: 1 };
      mockReq.body = { oldPassword: 'admin123', newPassword: '123' };
      
      await authController.changePassword(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 400);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '新密码长度不能少于6位'
      }));
    });

    it('should return 404 when user is not found', async () => {
      mockReq.user = { id: 999 };
      mockReq.body = { oldPassword: 'admin123', newPassword: 'newpassword' };
      
      pool.__setMockResult([[]]);
      
      await authController.changePassword(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 404);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '用户不存在'
      }));
    });

    it('should return 400 when old password is incorrect', async () => {
      mockReq.user = { id: 1 };
      mockReq.body = { oldPassword: 'wrongpassword', newPassword: 'newpassword' };
      
      pool.__setMockResult([[mockUsers[0]]]);
      
      await authController.changePassword(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 400);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '旧密码错误'
      }));
    });

    it('should return 200 when password is changed successfully', async () => {
      mockReq.user = { id: 1 };
      mockReq.body = { oldPassword: 'admin123', newPassword: 'newpassword' };
      
      pool.__setNextResults([
        Promise.resolve([[mockUsers[0]]]),
        Promise.resolve([{ affectedRows: 1 }])
      ]);
      
      await authController.changePassword(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        message: '密码修改成功'
      }));
    });
  });
});
