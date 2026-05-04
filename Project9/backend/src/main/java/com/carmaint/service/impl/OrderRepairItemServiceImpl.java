package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.OrderRepairItem;
import com.carmaint.mapper.OrderRepairItemMapper;
import com.carmaint.service.OrderRepairItemService;
import org.springframework.stereotype.Service;

@Service
public class OrderRepairItemServiceImpl extends ServiceImpl<OrderRepairItemMapper, OrderRepairItem> implements OrderRepairItemService {
}
