const express = require('express');
const router = express.Router();
const { body } = require('express-validator');
const feedingRecordController = require('../controllers/feedingRecordController');
const { authenticate, authorize } = require('../middleware/auth');

router.use(authenticate);

router.get('/booking/:bookingId', feedingRecordController.getRecordsByBooking);

router.post('/', authorize('admin', 'staff'), [
  body('bookingId').notEmpty().withMessage('预约ID不能为空'),
  body('type').isIn(['feed', 'water', 'exercise', 'medication', 'grooming', 'health', 'other']).withMessage('记录类型无效'),
  body('content').notEmpty().withMessage('记录内容不能为空')
], feedingRecordController.createRecord);

router.put('/:id', authorize('admin', 'staff'), feedingRecordController.updateRecord);

router.delete('/:id', authorize('admin', 'staff'), feedingRecordController.deleteRecord);

module.exports = router;
