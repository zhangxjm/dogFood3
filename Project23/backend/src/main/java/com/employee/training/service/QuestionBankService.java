package com.employee.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.QuestionBank;

public interface QuestionBankService extends IService<QuestionBank> {
    
    Page<QuestionBank> pageQuestions(Page<QuestionBank> page, 
                                      String questionType, 
                                      String difficulty,
                                      Long categoryId,
                                      String content);
}
