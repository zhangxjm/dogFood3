package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.RepairItem;
import com.carmaint.mapper.RepairItemMapper;
import com.carmaint.service.RepairItemService;
import org.springframework.stereotype.Service;

@Service
public class RepairItemServiceImpl extends ServiceImpl<RepairItemMapper, RepairItem> implements RepairItemService {
}
