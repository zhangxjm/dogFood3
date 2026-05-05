const express = require('express');
const router = express.Router();
const { body } = require('express-validator');
const userController = require('../controllers/userController');
const { authenticate, authorize } = require('../middleware/auth');

router.use(authenticate);
router.use(authorize('admin'));

router.get('/', userController.getAllUsers);

router.get('/:id', userController.getUserById);

router.post('/', [
  body('username').isLength({ min: 3, max: 50 }).withMessage('用户名长度为3-50个字符'),
  body('password').isLength({ min: 6 }).withMessage('密码至少6个字符'),
  body('role').isIn(['admin', 'staff', 'customer']).withMessage('角色无效'),
  body('status').optional().isIn([0, 1]).withMessage('状态无效')
], userController.createUser);

router.put('/:id', userController.updateUser);

router.delete('/:id', userController.deleteUser);

router.post('/:id/reset-password', userController.resetPassword);

module.exports = router;
