package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.PartsCategory;
import com.carmaint.mapper.PartsCategoryMapper;
import com.carmaint.service.PartsCategoryService;
import org.springframework.stereotype.Service;

@Service
public class PartsCategoryServiceImpl extends ServiceImpl<PartsCategoryMapper, PartsCategory> implements PartsCategoryService {
}
