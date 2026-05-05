package com.employee.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.QuestionBank;
import com.employee.training.mapper.QuestionBankMapper;
import com.employee.training.service.QuestionBankService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
public class QuestionBankServiceImpl extends ServiceImpl<QuestionBankMapper, QuestionBank> implements QuestionBankService {

    @Override
    public Page<QuestionBank> pageQuestions(Page<QuestionBank> page, 
                                             String questionType, 
                                             String difficulty,
                                             Long categoryId,
                                             String content) {
        LambdaQueryWrapper<QuestionBank> wrapper = new LambdaQueryWrapper<QuestionBank>()
                .eq(StringUtils.hasText(questionType), QuestionBank::getQuestionType, questionType)
                .eq(StringUtils.hasText(difficulty), QuestionBank::getDifficulty, difficulty)
                .eq(categoryId != null, QuestionBank::getCategoryId, categoryId)
                .like(StringUtils.hasText(content), QuestionBank::getContent, content)
                .orderByDesc(QuestionBank::getCreateTime);

        return this.page(page, wrapper);
    }
}
