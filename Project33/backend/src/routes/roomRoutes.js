const express = require('express');
const router = express.Router();
const roomController = require('../controllers/roomController');
const { authenticate, authorize } = require('../middleware/auth');

router.use(authenticate);

router.get('/', roomController.getAllRooms);

router.get('/available', roomController.getAvailableRooms);

router.get('/:id', roomController.getRoomById);

router.post('/', authorize('admin', 'staff'), roomController.createRoom);

router.put('/:id', authorize('admin', 'staff'), roomController.updateRoom);

router.delete('/:id', authorize('admin'), roomController.deleteRoom);

router.put('/:id/status', authorize('admin', 'staff'), roomController.updateRoomStatus);

module.exports = router;
