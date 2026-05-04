package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.CarBrand;
import com.carmaint.mapper.CarBrandMapper;
import com.carmaint.service.CarBrandService;
import org.springframework.stereotype.Service;

@Service
public class CarBrandServiceImpl extends ServiceImpl<CarBrandMapper, CarBrand> implements CarBrandService {
}
