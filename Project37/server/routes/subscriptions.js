const express = require('express');
const router = express.Router();
const subscriptionController = require('../controllers/subscriptionController');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

router.get('/my', verifyToken, subscriptionController.getUserSubscriptions);
router.post('/', verifyToken, subscriptionController.createSubscription);
router.get('/my/:id', verifyToken, subscriptionController.getSubscriptionById);
router.put('/my/:id/status', verifyToken, subscriptionController.updateSubscriptionStatus);

router.get('/', verifyToken, verifyAdmin, subscriptionController.getAllSubscriptions);

module.exports = router;
