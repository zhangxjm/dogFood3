package com.employee.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.UserAnswer;
import com.employee.training.mapper.UserAnswerMapper;
import com.employee.training.service.UserAnswerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAnswerServiceImpl extends ServiceImpl<UserAnswerMapper, UserAnswer> implements UserAnswerService {

    @Override
    public void saveAnswer(Long examRecordId, Long questionId, String userAnswer) {
        UserAnswer existing = this.getOne(new LambdaQueryWrapper<UserAnswer>()
                .eq(UserAnswer::getExamRecordId, examRecordId)
                .eq(UserAnswer::getQuestionId, questionId));

        if (existing == null) {
            existing = new UserAnswer();
            existing.setExamRecordId(examRecordId);
            existing.setQuestionId(questionId);
            existing.setUserAnswer(userAnswer);
            this.save(existing);
        } else {
            existing.setUserAnswer(userAnswer);
            this.updateById(existing);
        }
    }

    @Override
    public List<UserAnswer> getByExamRecordId(Long examRecordId) {
        return this.list(new LambdaQueryWrapper<UserAnswer>()
                .eq(UserAnswer::getExamRecordId, examRecordId)
                .orderByAsc(UserAnswer::getId));
    }
}
