package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.OrderParts;
import com.carmaint.mapper.OrderPartsMapper;
import com.carmaint.service.OrderPartsService;
import org.springframework.stereotype.Service;

@Service
public class OrderPartsServiceImpl extends ServiceImpl<OrderPartsMapper, OrderParts> implements OrderPartsService {
}
