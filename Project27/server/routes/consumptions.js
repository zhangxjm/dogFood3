const express = require('express');
const router = express.Router();
const consumptionController = require('../controllers/consumptionController');
const { authenticateToken } = require('../middleware/auth');

router.get('/', authenticateToken, consumptionController.getAllRecords);
router.get('/:id', authenticateToken, consumptionController.getRecordById);
router.post('/', authenticateToken, consumptionController.createRecord);
router.get('/member/:member_id', authenticateToken, consumptionController.getMemberRecords);

module.exports = router;
