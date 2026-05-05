const express = require('express');
const router = express.Router();
const statisticsController = require('../controllers/statisticsController');
const { authenticateToken, authorizeAdmin } = require('../middleware/auth');

router.get('/dashboard', authenticateToken, statisticsController.getDashboardStats);
router.get('/revenue', authenticateToken, authorizeAdmin, statisticsController.getRevenueStats);
router.get('/services', authenticateToken, authorizeAdmin, statisticsController.getServiceStats);
router.get('/technicians', authenticateToken, authorizeAdmin, statisticsController.getTechnicianStats);
router.get('/members', authenticateToken, authorizeAdmin, statisticsController.getMemberStats);
router.get('/appointments-trend', authenticateToken, statisticsController.getAppointmentTrend);

module.exports = router;
