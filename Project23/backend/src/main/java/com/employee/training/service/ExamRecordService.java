package com.employee.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.ExamRecord;

public interface ExamRecordService extends IService<ExamRecord> {
    
    ExamRecord startExam(Long paperId);
    
    void submitExam(Long examRecordId);
    
    ExamRecord getDetail(Long id);
    
    Page<ExamRecord> pageMyRecords(Page<ExamRecord> page, Long userId);
    
    Page<ExamRecord> pageAllRecords(Page<ExamRecord> page, Long paperId, Long userId, String status);
    
    void autoGrade(Long examRecordId);
}
