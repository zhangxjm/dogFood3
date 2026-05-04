package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.MaintainPackage;
import com.carmaint.mapper.MaintainPackageMapper;
import com.carmaint.service.MaintainPackageService;
import org.springframework.stereotype.Service;

@Service
public class MaintainPackageServiceImpl extends ServiceImpl<MaintainPackageMapper, MaintainPackage> implements MaintainPackageService {
}
