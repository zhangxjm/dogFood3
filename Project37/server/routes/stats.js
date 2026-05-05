const express = require('express');
const router = express.Router();
const statsController = require('../controllers/statsController');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

router.get('/dashboard', verifyToken, verifyAdmin, statsController.getDashboardStats);
router.get('/orders', verifyToken, verifyAdmin, statsController.getOrderStats);
router.get('/subscriptions', verifyToken, verifyAdmin, statsController.getSubscriptionStats);

module.exports = router;
