package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.CarOwner;
import com.carmaint.mapper.CarOwnerMapper;
import com.carmaint.service.CarOwnerService;
import org.springframework.stereotype.Service;

@Service
public class CarOwnerServiceImpl extends ServiceImpl<CarOwnerMapper, CarOwner> implements CarOwnerService {
}
