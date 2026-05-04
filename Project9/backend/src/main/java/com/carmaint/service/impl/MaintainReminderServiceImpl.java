package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.MaintainReminder;
import com.carmaint.mapper.MaintainReminderMapper;
import com.carmaint.service.MaintainReminderService;
import org.springframework.stereotype.Service;

@Service
public class MaintainReminderServiceImpl extends ServiceImpl<MaintainReminderMapper, MaintainReminder> implements MaintainReminderService {
}
