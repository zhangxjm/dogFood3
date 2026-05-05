package com.employee.training.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.ExamPaperQuestion;
import com.employee.training.mapper.ExamPaperQuestionMapper;
import com.employee.training.service.ExamPaperQuestionService;
import org.springframework.stereotype.Service;

@Service
public class ExamPaperQuestionServiceImpl extends ServiceImpl<ExamPaperQuestionMapper, ExamPaperQuestion> implements ExamPaperQuestionService {
}
