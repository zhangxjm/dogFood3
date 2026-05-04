package com.office.supply.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.supply.entity.Supply;
import com.office.supply.mapper.SupplyMapper;
import com.office.supply.service.SupplyService;
import org.springframework.stereotype.Service;

@Service
public class SupplyServiceImpl extends ServiceImpl<SupplyMapper, Supply> implements SupplyService {
}