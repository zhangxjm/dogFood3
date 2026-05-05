const express = require('express');
const router = express.Router();
const userController = require('../controllers/userController');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

router.get('/', verifyToken, verifyAdmin, userController.getAllUsers);
router.get('/:id', verifyToken, verifyAdmin, userController.getUserById);
router.put('/:id', verifyToken, verifyAdmin, userController.updateUser);
router.post('/:id/reset-password', verifyToken, verifyAdmin, userController.resetPassword);
router.delete('/:id', verifyToken, verifyAdmin, userController.deleteUser);

module.exports = router;
