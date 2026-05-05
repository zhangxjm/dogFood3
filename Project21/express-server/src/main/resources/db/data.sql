USE express_management;

INSERT INTO employee (username, password, name, phone, role, status) VALUES
('admin', MD5('admin123'), '系统管理员', '13800138000', 1, 1),
('staff1', MD5('123456'), '张三', '13800138001', 2, 1),
('staff2', MD5('123456'), '李四', '13800138002', 2, 1);

INSERT INTO express_package (tracking_number, pickup_code, sender_name, sender_phone, sender_address, 
    receiver_name, receiver_phone, receiver_address, express_company, package_type, weight, freight, status, in_time, expire_time)
VALUES
('SF1234567890123', 'EX05051001', '王五', '13900139001', '北京市朝阳区xxx路xxx号',
 '赵六', '13900139002', '上海市浦东新区xxx路xxx号', '顺丰', '普通', 2.5, 24.0, 1, 
 DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 7 DAY)),

('ZT9876543210987', 'EX05051002', '钱七', '13900139003', '广州市天河区xxx路xxx号',
 '孙八', '13900139004', '深圳市南山区xxx路xxx号', '中通', '普通', 1.2, 12.0, 1, 
 DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 7 DAY)),

('YT1122334455667', 'EX05051003', '周九', '13900139005', '杭州市西湖区xxx路xxx号',
 '吴十', '13900139006', '南京市鼓楼区xxx路xxx号', '圆通', '易碎品', 3.0, 30.0, 1, 
 DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY)),

('EMS7788990011223', 'EX05051004', '郑十一', '13900139007', '成都市武侯区xxx路xxx号',
 '冯十二', '13900139008', '重庆市渝中区xxx路xxx号', 'EMS', '普通', 5.0, 31.0, 2, 
 DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY));
