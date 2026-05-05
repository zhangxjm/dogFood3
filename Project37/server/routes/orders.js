const express = require('express');
const router = express.Router();
const orderController = require('../controllers/orderController');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

router.get('/my', verifyToken, orderController.getUserOrders);
router.post('/', verifyToken, orderController.createOrder);
router.get('/my/:id', verifyToken, orderController.getOrderById);
router.put('/my/:id/status', verifyToken, orderController.updateOrderStatus);

router.get('/', verifyToken, verifyAdmin, orderController.getAllOrders);
router.put('/:id/status', verifyToken, verifyAdmin, orderController.adminUpdateOrderStatus);

module.exports = router;
