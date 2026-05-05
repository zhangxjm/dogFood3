package com.employee.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.ExamPaper;
import com.employee.training.entity.ExamPaperQuestion;
import com.employee.training.entity.QuestionBank;
import com.employee.training.mapper.ExamPaperMapper;
import com.employee.training.service.ExamPaperQuestionService;
import com.employee.training.service.ExamPaperService;
import com.employee.training.service.QuestionBankService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamPaperServiceImpl extends ServiceImpl<ExamPaperMapper, ExamPaper> implements ExamPaperService {

    private final ExamPaperQuestionService examPaperQuestionService;
    private final QuestionBankService questionBankService;

    @Override
    public Page<ExamPaper> pagePapers(Page<ExamPaper> page, String paperName, Integer status) {
        LambdaQueryWrapper<ExamPaper> wrapper = new LambdaQueryWrapper<ExamPaper>()
                .like(StringUtils.hasText(paperName), ExamPaper::getPaperName, paperName)
                .eq(status != null, ExamPaper::getStatus, status)
                .orderByDesc(ExamPaper::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public ExamPaper getDetail(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper != null) {
            List<ExamPaperQuestion> paperQuestions = examPaperQuestionService.list(
                    new LambdaQueryWrapper<ExamPaperQuestion>()
                            .eq(ExamPaperQuestion::getPaperId, id)
                            .orderByAsc(ExamPaperQuestion::getSortOrder)
            );
            
            if (!paperQuestions.isEmpty()) {
                List<Long> questionIds = paperQuestions.stream()
                        .map(ExamPaperQuestion::getQuestionId)
                        .collect(Collectors.toList());
                
                Map<Long, QuestionBank> questionMap = questionBankService.listByIds(questionIds).stream()
                        .collect(Collectors.toMap(QuestionBank::getId, q -> q));
                
                paperQuestions.forEach(pq -> pq.setQuestion(questionMap.get(pq.getQuestionId())));
            }
            
            paper.setPaperQuestions(paperQuestions);
        }
        return paper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addQuestions(Long paperId, List<Long> questionIds) {
        ExamPaper paper = this.getById(paperId);
        if (paper == null) {
            throw new IllegalArgumentException("试卷不存在");
        }
        
        List<ExamPaperQuestion> existingQuestions = examPaperQuestionService.list(
                new LambdaQueryWrapper<ExamPaperQuestion>()
                        .eq(ExamPaperQuestion::getPaperId, paperId)
        );
        
        List<Long> existingQuestionIds = existingQuestions.stream()
                .map(ExamPaperQuestion::getQuestionId)
                .collect(Collectors.toList());
        
        int maxSortOrder = existingQuestions.stream()
                .map(ExamPaperQuestion::getSortOrder)
                .max(Integer::compareTo)
                .orElse(0);
        
        List<QuestionBank> questions = questionBankService.listByIds(questionIds);
        Map<Long, QuestionBank> questionMap = questions.stream()
                .collect(Collectors.toMap(QuestionBank::getId, q -> q));
        
        for (Long questionId : questionIds) {
            if (!existingQuestionIds.contains(questionId)) {
                QuestionBank question = questionMap.get(questionId);
                if (question != null) {
                    ExamPaperQuestion pq = new ExamPaperQuestion();
                    pq.setPaperId(paperId);
                    pq.setQuestionId(questionId);
                    pq.setSortOrder(++maxSortOrder);
                    pq.setScore(question.getScore());
                    examPaperQuestionService.save(pq);
                }
            }
        }
        
        updatePaperStats(paperId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeQuestion(Long paperId, Long questionId) {
        examPaperQuestionService.remove(new LambdaQueryWrapper<ExamPaperQuestion>()
                .eq(ExamPaperQuestion::getPaperId, paperId)
                .eq(ExamPaperQuestion::getQuestionId, questionId));
        
        updatePaperStats(paperId);
    }

    @Override
    public void updateQuestionOrder(Long paperId, Long questionId, Integer sortOrder) {
        ExamPaperQuestion pq = examPaperQuestionService.getOne(new LambdaQueryWrapper<ExamPaperQuestion>()
                .eq(ExamPaperQuestion::getPaperId, paperId)
                .eq(ExamPaperQuestion::getQuestionId, questionId));
        
        if (pq != null) {
            pq.setSortOrder(sortOrder);
            examPaperQuestionService.updateById(pq);
        }
    }

    @Override
    public void publish(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper == null) {
            throw new IllegalArgumentException("试卷不存在");
        }
        paper.setStatus(ExamPaper.STATUS_PUBLISHED);
        this.updateById(paper);
    }

    @Override
    public void archive(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper == null) {
            throw new IllegalArgumentException("试卷不存在");
        }
        paper.setStatus(ExamPaper.STATUS_ARCHIVED);
        this.updateById(paper);
    }

    private void updatePaperStats(Long paperId) {
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionService.list(
                new LambdaQueryWrapper<ExamPaperQuestion>()
                        .eq(ExamPaperQuestion::getPaperId, paperId)
        );
        
        ExamPaper paper = this.getById(paperId);
        if (paper != null) {
            paper.setQuestionCount(paperQuestions.size());
            BigDecimal totalScore = paperQuestions.stream()
                    .map(ExamPaperQuestion::getScore)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            paper.setTotalScore(totalScore);
            this.updateById(paper);
        }
    }
}
