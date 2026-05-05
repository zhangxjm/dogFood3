const express = require('express');
const router = express.Router();
const deliveryController = require('../controllers/deliveryController');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

router.get('/', verifyToken, verifyAdmin, deliveryController.getDeliveries);
router.post('/', verifyToken, verifyAdmin, deliveryController.createDelivery);
router.get('/:id', verifyToken, verifyAdmin, deliveryController.getDeliveryById);
router.put('/:id', verifyToken, verifyAdmin, deliveryController.updateDelivery);
router.delete('/:id', verifyToken, verifyAdmin, deliveryController.deleteDelivery);

module.exports = router;
