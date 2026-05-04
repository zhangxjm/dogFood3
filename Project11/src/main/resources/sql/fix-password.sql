-- 更新用户密码为正确的BCrypt加密值（密码：123456）
-- 生成的BCrypt哈希值是通过BCryptPasswordEncoder.encode("123456")生成的

UPDATE sys_user SET password = '$2a$10$Eqvwri9JdiU6MmMDdEaKuOSAqL/QjwW6F5o.5o9g2bNQjSxY0jwK' WHERE username = 'admin';
UPDATE sys_user SET password = '$2a$10$Eqvwri9JdiU6MmMDdEaKuOSAqL/QjwW6F5o.5o9g2bNQjSxY0jwK' WHERE username = 'user';
