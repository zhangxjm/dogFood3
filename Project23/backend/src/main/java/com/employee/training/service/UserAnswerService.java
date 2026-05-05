package com.employee.training.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.UserAnswer;

import java.util.List;

public interface UserAnswerService extends IService<UserAnswer> {
    
    void saveAnswer(Long examRecordId, Long questionId, String userAnswer);
    
    List<UserAnswer> getByExamRecordId(Long examRecordId);
}
