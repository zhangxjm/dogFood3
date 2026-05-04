package com.office.supply.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.supply.entity.SupplyCategory;
import com.office.supply.mapper.SupplyCategoryMapper;
import com.office.supply.service.SupplyCategoryService;
import org.springframework.stereotype.Service;

@Service
public class SupplyCategoryServiceImpl extends ServiceImpl<SupplyCategoryMapper, SupplyCategory> implements SupplyCategoryService {
}