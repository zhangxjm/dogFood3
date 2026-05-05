const express = require('express');
const router = express.Router();
const snackController = require('../controllers/snackController');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

router.get('/', snackController.getAllSnacks);
router.get('/categories', snackController.getCategories);
router.get('/:id', snackController.getSnackById);

router.post('/', verifyToken, verifyAdmin, snackController.createSnack);
router.put('/:id', verifyToken, verifyAdmin, snackController.updateSnack);
router.delete('/:id', verifyToken, verifyAdmin, snackController.deleteSnack);

module.exports = router;
