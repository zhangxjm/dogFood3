package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.Parts;
import com.carmaint.mapper.PartsMapper;
import com.carmaint.service.PartsService;
import org.springframework.stereotype.Service;

@Service
public class PartsServiceImpl extends ServiceImpl<PartsMapper, Parts> implements PartsService {
}
