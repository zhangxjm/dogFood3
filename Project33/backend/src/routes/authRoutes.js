const express = require('express');
const router = express.Router();
const { body } = require('express-validator');
const authController = require('../controllers/authController');
const { authenticate } = require('../middleware/auth');

router.post('/register', [
  body('username').isLength({ min: 3, max: 50 }).withMessage('用户名长度为3-50个字符'),
  body('password').isLength({ min: 6 }).withMessage('密码至少6个字符'),
  body('realName').optional().isLength({ max: 50 }).withMessage('真实姓名最多50个字符'),
  body('phone').optional().isMobilePhone('zh-CN').withMessage('请输入有效的手机号')
], authController.register);

router.post('/login', [
  body('username').notEmpty().withMessage('用户名不能为空'),
  body('password').notEmpty().withMessage('密码不能为空')
], authController.login);

router.get('/me', authenticate, authController.getCurrentUser);

router.put('/profile', authenticate, authController.updateProfile);

router.put('/password', authenticate, [
  body('oldPassword').notEmpty().withMessage('原密码不能为空'),
  body('newPassword').isLength({ min: 6 }).withMessage('新密码至少6个字符')
], authController.changePassword);

module.exports = router;
