const { User, Room } = require('./models');

const initData = async () => {
  try {
    const adminCount = await User.count({ where: { role: 'admin' } });
    
    if (adminCount === 0) {
      await User.create({
        username: 'admin',
        password: 'admin123',
        realName: '管理员',
        phone: '13800138000',
        role: 'admin',
        status: 1
      });
      console.log('默认管理员账号已创建: admin / admin123');
    }

    const staffCount = await User.count({ where: { role: 'staff' } });
    
    if (staffCount === 0) {
      await User.create({
        username: 'staff',
        password: 'staff123',
        realName: '员工',
        phone: '13800138001',
        role: 'staff',
        status: 1
      });
      console.log('默认员工账号已创建: staff / staff123');
    }

    const roomCount = await Room.count();
    
    if (roomCount === 0) {
      const rooms = [
        { roomNumber: 'A001', type: 'standard', name: '标准间A001', capacity: 1, pricePerDay: 88.00, description: '标准宠物间，配备基础设施', status: 'available' },
        { roomNumber: 'A002', type: 'standard', name: '标准间A002', capacity: 1, pricePerDay: 88.00, description: '标准宠物间，配备基础设施', status: 'available' },
        { roomNumber: 'A003', type: 'standard', name: '标准间A003', capacity: 2, pricePerDay: 108.00, description: '双宠标准间，适合两只宠物', status: 'available' },
        { roomNumber: 'B001', type: 'premium', name: '高级间B001', capacity: 1, pricePerDay: 168.00, description: '高级宠物间，空间更大，配备空调', status: 'available' },
        { roomNumber: 'B002', type: 'premium', name: '高级间B002', capacity: 1, pricePerDay: 168.00, description: '高级宠物间，空间更大，配备空调', status: 'available' },
        { roomNumber: 'C001', type: 'luxury', name: '豪华间C001', capacity: 2, pricePerDay: 298.00, description: '豪华套间，独立空间，24小时监控', status: 'available' }
      ];

      await Room.bulkCreate(rooms);
      console.log('默认房间数据已创建');
    }

    console.log('数据初始化完成');
  } catch (error) {
    console.error('数据初始化失败:', error);
  }
};

module.exports = initData;
