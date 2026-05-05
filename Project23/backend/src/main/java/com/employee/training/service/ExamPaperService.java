package com.employee.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.ExamPaper;

import java.util.List;

public interface ExamPaperService extends IService<ExamPaper> {
    
    Page<ExamPaper> pagePapers(Page<ExamPaper> page, String paperName, Integer status);
    
    ExamPaper getDetail(Long id);
    
    void addQuestions(Long paperId, List<Long> questionIds);
    
    void removeQuestion(Long paperId, Long questionId);
    
    void updateQuestionOrder(Long paperId, Long questionId, Integer sortOrder);
    
    void publish(Long id);
    
    void archive(Long id);
}
