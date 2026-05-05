const sinon = require("sinon");
const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");

const mockPool = {
  query: sinon.stub(),
};

const mockToken = jwt.sign(
  { id: 1, username: "admin", role: "admin", name: "系统管理员" },
  process.env.JWT_SECRET || "test_jwt_secret",
  { expiresIn: "1h" },
);

const mockUserToken = jwt.sign(
  { id: 2, username: "employee", role: "employee", name: "普通员工" },
  process.env.JWT_SECRET || "test_jwt_secret",
  { expiresIn: "1h" },
);

const mockUsers = [
  {
    id: 1,
    username: "admin",
    password: bcrypt.hashSync("admin123", 10),
    role: "admin",
    name: "系统管理员",
    phone: "13800138000",
    email: "admin@example.com",
    status: "active",
  },
  {
    id: 2,
    username: "employee",
    password: bcrypt.hashSync("123456", 10),
    role: "employee",
    name: "普通员工",
    phone: "13800000001",
    email: "employee@example.com",
    status: "active",
  },
];

const mockServices = [
  {
    id: 1,
    name: "基础美甲护理",
    category: "nail",
    price: 98.0,
    duration: 45,
    status: "active",
  },
  {
    id: 2,
    name: "法式美甲",
    category: "nail",
    price: 168.0,
    duration: 60,
    status: "active",
  },
  {
    id: 3,
    name: "基础嫁接睫毛",
    category: "eyelash",
    price: 198.0,
    duration: 60,
    status: "active",
  },
];

const mockTechnicians = [
  {
    id: 1,
    name: "小美",
    phone: "13800000001",
    skills: '["美甲", "美睫"]',
    status: "active",
  },
  {
    id: 2,
    name: "小丽",
    phone: "13800000002",
    skills: '["美甲"]',
    status: "active",
  },
];

const mockMembers = [
  {
    id: 1,
    name: "张三",
    phone: "13900000001",
    level: "普通会员",
    balance: 1000.0,
    points: 500,
    status: "active",
  },
  {
    id: 2,
    name: "李四",
    phone: "13900000002",
    level: "黄金会员",
    balance: 5000.0,
    points: 2000,
    status: "active",
  },
];

const mockAppointments = [
  {
    id: 1,
    customer_name: "测试客户",
    customer_phone: "13812345678",
    service_name: "基础美甲护理",
    technician_name: "小美",
    appointment_date: "2026-05-06",
    appointment_time: "10:00:00",
    status: "pending",
  },
];

const mockConsumptions = [
  {
    id: 1,
    customer_name: "测试客户",
    customer_phone: "13812345678",
    service_name: "基础美甲护理",
    technician_name: "小美",
    price: 98.0,
    actual_amount: 98.0,
    payment_method: "cash",
    consumption_time: "2026-05-05 10:30:00",
  },
];

const resetMocks = () => {
  mockPool.query.reset();
};

const mockQuery = (sql, params) => {
  if (sql.includes("SELECT * FROM users WHERE username")) {
    const username = params[0];
    const user = mockUsers.find((u) => u.username === username);
    return [user ? [user] : []];
  }

  if (sql.includes("SELECT * FROM users WHERE id")) {
    const id = params[0];
    const user = mockUsers.find((u) => u.id === id);
    return [user ? [user] : []];
  }

  if (
    sql.includes(
      "SELECT id, username, name, role, phone, email, status, created_at FROM users WHERE id",
    )
  ) {
    const id = params[0];
    const user = mockUsers.find((u) => u.id === id);
    if (user) {
      const { password, ...safeUser } = user;
      return [[safeUser]];
    }
    return [[]];
  }

  if (sql.includes("SELECT * FROM services") && sql.includes("WHERE")) {
    if (sql.includes("status")) {
      return [mockServices.filter((s) => s.status === params[0])];
    }
    if (sql.includes("id")) {
      const id = params[0];
      const service = mockServices.find((s) => s.id === id);
      return [service ? [service] : []];
    }
  }

  if (sql.includes("SELECT * FROM services")) {
    return [mockServices];
  }

  if (sql.includes("INSERT INTO services")) {
    return [{ insertId: mockServices.length + 1 }];
  }

  if (sql.includes("UPDATE services")) {
    return [{ affectedRows: 1 }];
  }

  if (sql.includes("DELETE FROM services")) {
    return [{ affectedRows: 1 }];
  }

  if (sql.includes("SELECT * FROM technicians")) {
    if (sql.includes("id")) {
      const id = params[0];
      const tech = mockTechnicians.find((t) => t.id === id);
      return [tech ? [tech] : []];
    }
    return [mockTechnicians];
  }

  if (sql.includes("INSERT INTO technicians")) {
    return [{ insertId: mockTechnicians.length + 1 }];
  }

  if (sql.includes("UPDATE technicians")) {
    return [{ affectedRows: 1 }];
  }

  if (sql.includes("DELETE FROM technicians")) {
    return [{ affectedRows: 1 }];
  }

  if (sql.includes("SELECT * FROM members")) {
    if (sql.includes("phone")) {
      const phone = params[0];
      const member = mockMembers.find((m) => m.phone === phone);
      return [member ? [member] : []];
    }
    if (sql.includes("id")) {
      const id = params[0];
      const member = mockMembers.find((m) => m.id === id);
      return [member ? [member] : []];
    }
    return [mockMembers];
  }

  if (sql.includes("INSERT INTO members")) {
    return [{ insertId: mockMembers.length + 1 }];
  }

  if (sql.includes("UPDATE members")) {
    return [{ affectedRows: 1 }];
  }

  if (sql.includes("SELECT * FROM appointments")) {
    return [mockAppointments];
  }

  if (sql.includes("INSERT INTO appointments")) {
    return [{ insertId: mockAppointments.length + 1 }];
  }

  if (sql.includes("UPDATE appointments")) {
    return [{ affectedRows: 1 }];
  }

  if (sql.includes("SELECT * FROM consumption_records")) {
    return [mockConsumptions];
  }

  if (sql.includes("INSERT INTO consumption_records")) {
    return [{ insertId: mockConsumptions.length + 1 }];
  }

  return [[], []];
};

module.exports = {
  mockPool,
  mockToken,
  mockUserToken,
  mockUsers,
  mockServices,
  mockTechnicians,
  mockMembers,
  mockAppointments,
  mockConsumptions,
  resetMocks,
  mockQuery,
};
