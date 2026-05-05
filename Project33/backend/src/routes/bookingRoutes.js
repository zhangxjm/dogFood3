const express = require('express');
const router = express.Router();
const { body } = require('express-validator');
const bookingController = require('../controllers/bookingController');
const { authenticate, authorize } = require('../middleware/auth');

router.use(authenticate);

router.get('/my', bookingController.getMyBookings);

router.get('/', authorize('admin', 'staff'), bookingController.getAllBookings);

router.get('/:id', bookingController.getBookingById);

router.post('/', [
  body('petId').notEmpty().withMessage('宠物ID不能为空'),
  body('roomId').notEmpty().withMessage('房间ID不能为空'),
  body('checkInDate').notEmpty().withMessage('入住日期不能为空'),
  body('checkOutDate').notEmpty().withMessage('离店日期不能为空')
], bookingController.createBooking);

router.put('/:id/status', authorize('admin', 'staff'), bookingController.updateBookingStatus);

router.post('/:id/cancel', bookingController.cancelBooking);

module.exports = router;
