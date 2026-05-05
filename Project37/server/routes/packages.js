const express = require('express');
const router = express.Router();
const packageController = require('../controllers/packageController');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

router.get('/', packageController.getAllPackages);
router.get('/:id', packageController.getPackageById);

router.post('/', verifyToken, verifyAdmin, packageController.createPackage);
router.put('/:id', verifyToken, verifyAdmin, packageController.updatePackage);
router.delete('/:id', verifyToken, verifyAdmin, packageController.deletePackage);

module.exports = router;
