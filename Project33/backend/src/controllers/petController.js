const { Op } = require('sequelize');
const { Pet, User } = require('../models');
const { validationResult } = require('express-validator');

exports.getMyPets = async (req, res) => {
  try {
    const pets = await Pet.findAll({
      where: { userId: req.user.id },
      order: [['createdAt', 'DESC']]
    });

    res.json({
      success: true,
      data: pets
    });
  } catch (error) {
    console.error('GetMyPets error:', error);
    res.status(500).json({
      success: false,
      message: '获取宠物列表失败',
      error: error.message
    });
  }
};

exports.getAllPets = async (req, res) => {
  try {
    const { page = 1, pageSize = 10, keyword, type, userId } = req.query;
    const offset = (page - 1) * pageSize;

    const where = {};
    if (keyword) {
      where.name = { [Op.like]: `%${keyword}%` };
    }
    if (type) {
      where.type = type;
    }
    if (userId) {
      where.userId = userId;
    }

    const { count, rows } = await Pet.findAndCountAll({
      where,
      include: [
        {
          model: User,
          as: 'owner',
          attributes: ['id', 'username', 'realName', 'phone']
        }
      ],
      offset,
      limit: parseInt(pageSize),
      order: [['createdAt', 'DESC']]
    });

    res.json({
      success: true,
      data: {
        list: rows,
        total: count,
        page: parseInt(page),
        pageSize: parseInt(pageSize),
        totalPages: Math.ceil(count / pageSize)
      }
    });
  } catch (error) {
    console.error('GetAllPets error:', error);
    res.status(500).json({
      success: false,
      message: '获取宠物列表失败',
      error: error.message
    });
  }
};

exports.getPetById = async (req, res) => {
  try {
    const { id } = req.params;
    const pet = await Pet.findByPk(id, {
      include: [
        {
          model: User,
          as: 'owner',
          attributes: ['id', 'username', 'realName', 'phone']
        }
      ]
    });

    if (!pet) {
      return res.status(404).json({
        success: false,
        message: '宠物不存在'
      });
    }

    if (req.user.role === 'customer' && pet.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限查看该宠物'
      });
    }

    res.json({
      success: true,
      data: pet
    });
  } catch (error) {
    console.error('GetPetById error:', error);
    res.status(500).json({
      success: false,
      message: '获取宠物信息失败',
      error: error.message
    });
  }
};

exports.createPet = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: '参数验证失败',
        errors: errors.array()
      });
    }

    const petData = {
      ...req.body,
      userId: req.user.role === 'customer' ? req.user.id : req.body.userId
    };

    const pet = await Pet.create(petData);

    res.status(201).json({
      success: true,
      message: '创建成功',
      data: pet
    });
  } catch (error) {
    console.error('CreatePet error:', error);
    res.status(500).json({
      success: false,
      message: '创建宠物失败',
      error: error.message
    });
  }
};

exports.updatePet = async (req, res) => {
  try {
    const { id } = req.params;
    const pet = await Pet.findByPk(id);

    if (!pet) {
      return res.status(404).json({
        success: false,
        message: '宠物不存在'
      });
    }

    if (req.user.role === 'customer' && pet.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限修改该宠物'
      });
    }

    await Pet.update(req.body, { where: { id } });

    const updatedPet = await Pet.findByPk(id);

    res.json({
      success: true,
      message: '更新成功',
      data: updatedPet
    });
  } catch (error) {
    console.error('UpdatePet error:', error);
    res.status(500).json({
      success: false,
      message: '更新宠物失败',
      error: error.message
    });
  }
};

exports.deletePet = async (req, res) => {
  try {
    const { id } = req.params;
    const pet = await Pet.findByPk(id);

    if (!pet) {
      return res.status(404).json({
        success: false,
        message: '宠物不存在'
      });
    }

    if (req.user.role === 'customer' && pet.userId !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: '无权限删除该宠物'
      });
    }

    await pet.destroy();

    res.json({
      success: true,
      message: '删除成功'
    });
  } catch (error) {
    console.error('DeletePet error:', error);
    res.status(500).json({
      success: false,
      message: '删除宠物失败',
      error: error.message
    });
  }
};
