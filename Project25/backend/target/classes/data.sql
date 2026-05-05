-- 初始化管理员用户 (密码: admin123)
INSERT IGNORE INTO users (username, password, email, phone, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'admin@studyroom.com', '13800138000', 'ADMIN', 1);

-- 初始化普通用户 (密码: user123)
INSERT IGNORE INTO users (username, password, email, phone, role, status) VALUES
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'user1@studyroom.com', '13800138001', 'USER', 1),
('user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'user2@studyroom.com', '13800138002', 'USER', 1);

-- 初始化座位数据
INSERT IGNORE INTO seats (seat_number, floor, area, type, description, status) VALUES
('A001', 1, 'A区', 'NORMAL', '一楼A区普通座位', 1),
('A002', 1, 'A区', 'NORMAL', '一楼A区普通座位', 1),
('A003', 1, 'A区', 'VIP', '一楼A区VIP座位', 1),
('B001', 2, 'B区', 'NORMAL', '二楼B区普通座位', 1),
('B002', 2, 'B区', 'NORMAL', '二楼B区普通座位', 1),
('B003', 2, 'B区', 'VIP', '二楼B区VIP座位', 1);

-- 初始化时段数据
INSERT IGNORE INTO time_slots (slot_name, start_time, end_time, description, status) VALUES
('上午场', '08:00:00', '12:00:00', '上午8点到12点', 1),
('下午场', '13:00:00', '17:00:00', '下午1点到5点', 1),
('晚上场', '18:00:00', '22:00:00', '晚上6点到10点', 1),
('全天场', '08:00:00', '22:00:00', '全天8点到10点', 1);
