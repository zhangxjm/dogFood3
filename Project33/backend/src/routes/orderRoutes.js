const express = require('express');
const router = express.Router();
const orderController = require('../controllers/orderController');
const { authenticate, authorize } = require('../middleware/auth');

router.use(authenticate);

router.get('/statistics', authorize('admin', 'staff'), orderController.getStatistics);

router.get('/my', orderController.getMyOrders);

router.get('/', authorize('admin', 'staff'), orderController.getAllOrders);

router.get('/:id', orderController.getOrderById);

router.post('/from-booking', authorize('admin', 'staff'), orderController.createOrderFromBooking);

router.post('/:id/pay', orderController.payOrder);

router.put('/:id/status', authorize('admin', 'staff'), orderController.updateOrderStatus);

module.exports = router;
