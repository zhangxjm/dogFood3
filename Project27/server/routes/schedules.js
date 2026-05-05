const express = require('express');
const router = express.Router();
const scheduleController = require('../controllers/scheduleController');
const { authenticateToken, authorizeAdmin } = require('../middleware/auth');

router.get('/', authenticateToken, scheduleController.getSchedules);
router.post('/', authenticateToken, authorizeAdmin, scheduleController.createSchedule);
router.post('/batch', authenticateToken, authorizeAdmin, scheduleController.batchCreateSchedule);
router.put('/:id', authenticateToken, authorizeAdmin, scheduleController.updateSchedule);
router.delete('/:id', authenticateToken, authorizeAdmin, scheduleController.deleteSchedule);

module.exports = router;
