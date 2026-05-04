package com.music.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.InstrumentCategory;
import com.music.mapper.InstrumentCategoryMapper;
import com.music.service.InstrumentCategoryService;
import org.springframework.stereotype.Service;

@Service
public class InstrumentCategoryServiceImpl extends ServiceImpl<InstrumentCategoryMapper, InstrumentCategory> implements InstrumentCategoryService {
}
