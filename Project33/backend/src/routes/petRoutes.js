const express = require('express');
const router = express.Router();
const { body } = require('express-validator');
const petController = require('../controllers/petController');
const { authenticate, authorize } = require('../middleware/auth');

router.use(authenticate);

router.get('/my', petController.getMyPets);

router.get('/', authorize('admin', 'staff'), petController.getAllPets);

router.get('/:id', petController.getPetById);

router.post('/', [
  body('name').notEmpty().withMessage('宠物名称不能为空'),
  body('type').isIn(['dog', 'cat', 'other']).withMessage('宠物类型无效')
], petController.createPet);

router.put('/:id', petController.updatePet);

router.delete('/:id', petController.deletePet);

module.exports = router;
