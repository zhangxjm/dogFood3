const sinon = require('sinon');

jest.mock('../../config/database');

const pool = require('../../config/database');
const serviceController = require('../../controllers/serviceController');

const mockServices = [
  { id: 1, name: '基础美甲护理', category: 'nail', price: 98.00, duration: 45, status: 'active' },
  { id: 2, name: '法式美甲', category: 'nail', price: 168.00, duration: 60, status: 'active' },
  { id: 3, name: '基础嫁接睫毛', category: 'eyelash', price: 198.00, duration: 60, status: 'active' }
];

let mockReq, mockRes, mockNext;

describe('Service Controller', () => {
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

  describe('getAllServices', () => {
    it('should return all services without filters', async () => {
      pool.__setMockResult([mockServices]);
      
      await serviceController.getAllServices(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        data: mockServices
      }));
    });

    it('should return services filtered by category', async () => {
      mockReq.query = { category: 'nail' };
      const nailServices = mockServices.filter(s => s.category === 'nail');
      
      pool.__setMockResult([nailServices]);
      
      await serviceController.getAllServices(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        data: nailServices
      }));
    });

    it('should return services filtered by status', async () => {
      mockReq.query = { status: 'active' };
      const activeServices = mockServices.filter(s => s.status === 'active');
      
      pool.__setMockResult([activeServices]);
      
      await serviceController.getAllServices(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        data: activeServices
      }));
    });

    it('should return 500 when database error occurs', async () => {
      pool.__setShouldThrow('Database error');
      
      await serviceController.getAllServices(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 500);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '服务器内部错误'
      }));
    });
  });

  describe('getServiceById', () => {
    it('should return service when found', async () => {
      mockReq.params = { id: 1 };
      const service = mockServices[0];
      
      pool.__setMockResult([[service]]);
      
      await serviceController.getServiceById(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        data: service
      }));
    });

    it('should return 404 when service not found', async () => {
      mockReq.params = { id: 999 };
      
      pool.__setMockResult([[]]);
      
      await serviceController.getServiceById(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 404);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '服务不存在'
      }));
    });

    it('should return 500 when database error occurs', async () => {
      mockReq.params = { id: 1 };
      pool.__setShouldThrow('Database error');
      
      await serviceController.getServiceById(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 500);
    });
  });

  describe('createService', () => {
    it('should return 400 when required fields are missing', async () => {
      mockReq.body = { name: 'Test Service' };
      
      await serviceController.createService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 400);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '请填写必填字段'
      }));
    });

    it('should create service successfully', async () => {
      mockReq.body = {
        name: '测试服务',
        category: 'nail',
        description: '测试描述',
        price: 99.99,
        duration: 60
      };
      
      pool.__setMockResult([{ insertId: 4 }]);
      
      await serviceController.createService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 201);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        message: '服务创建成功',
        data: { id: 4 }
      }));
    });

    it('should use empty string when description is not provided', async () => {
      mockReq.body = {
        name: '测试服务',
        category: 'nail',
        price: 99.99,
        duration: 60
      };
      
      pool.__setMockResult([{ insertId: 4 }]);
      
      await serviceController.createService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 201);
    });

    it('should return 500 when database error occurs', async () => {
      mockReq.body = {
        name: '测试服务',
        category: 'nail',
        price: 99.99,
        duration: 60
      };
      pool.__setShouldThrow('Database error');
      
      await serviceController.createService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 500);
    });
  });

  describe('updateService', () => {
    it('should return 404 when service not found', async () => {
      mockReq.params = { id: 999 };
      mockReq.body = { name: 'Updated Name' };
      
      pool.__setMockResult([[]]);
      
      await serviceController.updateService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 404);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '服务不存在'
      }));
    });

    it('should return 400 when no fields to update', async () => {
      mockReq.params = { id: 1 };
      mockReq.body = {};
      
      pool.__setMockResult([[mockServices[0]]]);
      
      await serviceController.updateService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 400);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '没有要更新的字段'
      }));
    });

    it('should update service successfully', async () => {
      mockReq.params = { id: 1 };
      mockReq.body = {
        name: '更新后的服务名称',
        price: 199.99,
        status: 'inactive'
      };
      
      pool.__setNextResults([
        Promise.resolve([[mockServices[0]]]),
        Promise.resolve([{ affectedRows: 1 }])
      ]);
      
      await serviceController.updateService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        message: '服务更新成功'
      }));
    });

    it('should return 500 when database error occurs on first query', async () => {
      mockReq.params = { id: 1 };
      mockReq.body = { name: 'Updated' };
      
      pool.__setShouldThrow('Database error');
      
      await serviceController.updateService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 500);
    });
  });

  describe('deleteService', () => {
    it('should return 404 when service not found', async () => {
      mockReq.params = { id: 999 };
      
      pool.__setMockResult([[]]);
      
      await serviceController.deleteService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 404);
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: false,
        message: '服务不存在'
      }));
    });

    it('should delete service successfully', async () => {
      mockReq.params = { id: 1 };
      
      pool.__setNextResults([
        Promise.resolve([[mockServices[0]]]),
        Promise.resolve([{ affectedRows: 1 }])
      ]);
      
      await serviceController.deleteService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.json, sinon.match({
        success: true,
        message: '服务删除成功'
      }));
    });

    it('should return 500 when database error occurs on first query', async () => {
      mockReq.params = { id: 1 };
      
      pool.__setShouldThrow('Database error');
      
      await serviceController.deleteService(mockReq, mockRes, mockNext);
      
      sinon.assert.calledWith(mockRes.status, 500);
    });
  });
});
