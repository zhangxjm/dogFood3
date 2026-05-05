-- 美术画室预约管理系统数据库初始化
CREATE DATABASE IF NOT EXISTS art_studio DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE art_studio;

-- 画室表
CREATE TABLE IF NOT EXISTS studios (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL COMMENT '画室名称',
  address VARCHAR(255) COMMENT '地址',
  phone VARCHAR(20) COMMENT '联系电话',
  description TEXT COMMENT '画室描述',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 教师表
CREATE TABLE IF NOT EXISTS teachers (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL COMMENT '教师姓名',
  gender ENUM('男', '女') COMMENT '性别',
  phone VARCHAR(20) COMMENT '联系电话',
  email VARCHAR(100) COMMENT '邮箱',
  specialty VARCHAR(255) COMMENT '专业特长',
  avatar VARCHAR(255) COMMENT '头像',
  bio TEXT COMMENT '教师简介',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学员表
CREATE TABLE IF NOT EXISTS students (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL COMMENT '学员姓名',
  gender ENUM('男', '女') COMMENT '性别',
  phone VARCHAR(20) COMMENT '联系电话',
  email VARCHAR(100) COMMENT '邮箱',
  age INT COMMENT '年龄',
  total_hours INT DEFAULT 0 COMMENT '总课时',
  used_hours INT DEFAULT 0 COMMENT '已用课时',
  remaining_hours INT DEFAULT 0 COMMENT '剩余课时',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课程表
CREATE TABLE IF NOT EXISTS courses (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL COMMENT '课程名称',
  description TEXT COMMENT '课程描述',
  duration INT COMMENT '课程时长（分钟）',
  teacher_id INT COMMENT '授课教师ID',
  studio_id INT COMMENT '所属画室ID',
  price DECIMAL(10,2) COMMENT '课程价格',
  max_students INT DEFAULT 10 COMMENT '最大人数',
  schedule JSON COMMENT '课程安排',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE SET NULL,
  FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 预约表
CREATE TABLE IF NOT EXISTS bookings (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL COMMENT '学员ID',
  course_id INT NOT NULL COMMENT '课程ID',
  booking_date DATE NOT NULL COMMENT '预约日期',
  start_time TIME NOT NULL COMMENT '开始时间',
  end_time TIME NOT NULL COMMENT '结束时间',
  status ENUM('待确认', '已确认', '已完成', '已取消') DEFAULT '待确认' COMMENT '预约状态',
  hours_used DECIMAL(5,1) COMMENT '消耗课时',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 打卡记录表
CREATE TABLE IF NOT EXISTS check_ins (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL COMMENT '学员ID',
  booking_id INT COMMENT '预约ID',
  check_in_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '打卡时间',
  check_out_time TIMESTAMP NULL COMMENT '签退时间',
  status ENUM('已打卡', '已签退') DEFAULT '已打卡' COMMENT '状态',
  hours_counted DECIMAL(5,1) COMMENT '计入课时',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 作品表
CREATE TABLE IF NOT EXISTS artworks (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL COMMENT '学员ID',
  title VARCHAR(100) NOT NULL COMMENT '作品标题',
  description TEXT COMMENT '作品描述',
  image_url VARCHAR(255) NOT NULL COMMENT '图片URL',
  teacher_id INT COMMENT '指导教师ID',
  score INT COMMENT '评分',
  feedback TEXT COMMENT '教师点评',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课时统计表
CREATE TABLE IF NOT EXISTS hour_stats (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL COMMENT '学员ID',
  month DATE NOT NULL COMMENT '统计月份',
  total_hours DECIMAL(5,1) DEFAULT 0 COMMENT '当月总课时',
  used_hours DECIMAL(5,1) DEFAULT 0 COMMENT '当月已用课时',
  remaining_hours DECIMAL(5,1) DEFAULT 0 COMMENT '当月剩余课时',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  UNIQUE KEY unique_student_month (student_id, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 管理员表
CREATE TABLE IF NOT EXISTS admins (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码',
  name VARCHAR(50) COMMENT '姓名',
  role ENUM('超级管理员', '管理员') DEFAULT '管理员' COMMENT '角色',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认管理员账号
INSERT INTO admins (username, password, name, role) VALUES 
('admin', '$2a$10$OKFDx9fm354hP7dYKBfmceAplI5HdDCHl.uQQZ5W4.1cT8RiLEHcu', '系统管理员', '超级管理员');

-- 插入示例数据
INSERT INTO studios (name, address, phone, description) VALUES 
('阳光画室', '北京市朝阳区建国路88号', '010-12345678', '专业美术培训画室，提供素描、水彩、油画等多种课程'),
('艺苑画廊', '上海市浦东新区世纪大道100号', '021-87654321', '专注于少儿美术教育和成人兴趣培训');

INSERT INTO teachers (name, gender, phone, email, specialty, bio) VALUES 
('张老师', '男', '13800138001', 'zhang@art.com', '素描、油画', '中央美术学院毕业，10年教学经验'),
('李老师', '女', '13800138002', 'li@art.com', '水彩、国画', '清华大学美术学院毕业，8年教学经验');

INSERT INTO students (name, gender, phone, email, age, total_hours, used_hours, remaining_hours) VALUES 
('王小明', '男', '13900139001', 'wang@example.com', 12, 40, 15, 25),
('李小红', '女', '13900139002', 'li@example.com', 10, 30, 8, 22);

INSERT INTO courses (name, description, duration, teacher_id, studio_id, price, max_students, schedule) VALUES 
('基础素描班', '从基础开始学习素描技法，适合零基础学员', 90, 1, 1, 200.00, 8, '{"days": ["周一", "周三", "周五"], "time": "19:00-20:30"}'),
('少儿水彩班', '专为6-12岁儿童设计的水彩课程', 60, 2, 2, 150.00, 10, '{"days": ["周六", "周日"], "time": "10:00-11:00"}'),
('油画进阶班', '适合有一定基础的学员，深入学习油画技巧', 120, 1, 1, 300.00, 6, '{"days": ["周二", "周四"], "time": "19:00-21:00"}');
