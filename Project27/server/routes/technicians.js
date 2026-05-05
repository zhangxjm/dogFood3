const express = require('express');
const router = express.Router();
const technicianController = require('../controllers/technicianController');
const { authenticateToken, authorizeAdmin } = require('../middleware/auth');

router.get('/', authenticateToken, technicianController.getAllTechnicians);
router.get('/:id', authenticateToken, technicianController.getTechnicianById);
router.post('/', authenticateToken, authorizeAdmin, technicianController.createTechnician);
router.put('/:id', authenticateToken, authorizeAdmin, technicianController.updateTechnician);
router.delete('/:id', authenticateToken, authorizeAdmin, technicianController.deleteTechnician);

module.exports = router;
