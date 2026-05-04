package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.Vehicle;
import com.carmaint.mapper.VehicleMapper;
import com.carmaint.service.VehicleService;
import org.springframework.stereotype.Service;

@Service
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleService {
}
