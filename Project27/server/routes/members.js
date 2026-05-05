const express = require('express');
const router = express.Router();
const memberController = require('../controllers/memberController');
const { authenticateToken } = require('../middleware/auth');

router.get('/', authenticateToken, memberController.getAllMembers);
router.get('/:id', authenticateToken, memberController.getMemberById);
router.get('/phone/:phone', authenticateToken, memberController.getMemberByPhone);
router.post('/', authenticateToken, memberController.createMember);
router.put('/:id', authenticateToken, memberController.updateMember);
router.post('/:id/recharge', authenticateToken, memberController.rechargeBalance);
router.post('/:id/points', authenticateToken, memberController.updatePoints);
router.delete('/:id', authenticateToken, memberController.deleteMember);

module.exports = router;
