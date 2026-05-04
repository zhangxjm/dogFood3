package com.music.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.LessonRecord;
import com.music.mapper.LessonRecordMapper;
import com.music.service.LessonRecordService;
import org.springframework.stereotype.Service;

@Service
public class LessonRecordServiceImpl extends ServiceImpl<LessonRecordMapper, LessonRecord> implements LessonRecordService {
}
