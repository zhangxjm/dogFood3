package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.CarModel;
import com.carmaint.mapper.CarModelMapper;
import com.carmaint.service.CarModelService;
import org.springframework.stereotype.Service;

@Service
public class CarModelServiceImpl extends ServiceImpl<CarModelMapper, CarModel> implements CarModelService {
}
