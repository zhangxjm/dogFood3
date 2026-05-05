const express = require('express');
const router = express.Router();
const serviceController = require('../controllers/serviceController');
const { authenticateToken, authorizeAdmin } = require('../middleware/auth');

router.get('/', authenticateToken, serviceController.getAllServices);
router.get('/:id', authenticateToken, serviceController.getServiceById);
router.post('/', authenticateToken, authorizeAdmin, serviceController.createService);
router.put('/:id', authenticateToken, authorizeAdmin, serviceController.updateService);
router.delete('/:id', authenticateToken, authorizeAdmin, serviceController.deleteService);

module.exports = router;
