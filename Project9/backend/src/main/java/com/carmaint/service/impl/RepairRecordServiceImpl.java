package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.RepairRecord;
import com.carmaint.mapper.RepairRecordMapper;
import com.carmaint.service.RepairRecordService;
import org.springframework.stereotype.Service;

@Service
public class RepairRecordServiceImpl extends ServiceImpl<RepairRecordMapper, RepairRecord> implements RepairRecordService {
}
