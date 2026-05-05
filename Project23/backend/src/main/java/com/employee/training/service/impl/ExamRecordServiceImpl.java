package com.employee.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.*;
import com.employee.training.mapper.ExamRecordMapper;
import com.employee.training.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamRecordServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements ExamRecordService {

    private final UserService userService;
    private final ExamPaperService examPaperService;
    private final ExamPaperQuestionService examPaperQuestionService;
    private final QuestionBankService questionBankService;
    private final UserAnswerService userAnswerService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamRecord startExam(Long paperId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalArgumentException("请先登录");
        }

        ExamPaper paper = examPaperService.getById(paperId);
        if (paper == null) {
            throw new IllegalArgumentException("试卷不存在");
        }
        if (paper.getStatus() != ExamPaper.STATUS_PUBLISHED) {
            throw new IllegalArgumentException("试卷未发布，无法考试");
        }

        ExamRecord existingRecord = this.getOne(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getUserId, currentUser.getId())
                .eq(ExamRecord::getPaperId, paperId)
                .eq(ExamRecord::getStatus, ExamRecord.STATUS_IN_PROGRESS));

        if (existingRecord != null) {
            return existingRecord;
        }

        ExamRecord record = new ExamRecord();
        record.setUserId(currentUser.getId());
        record.setPaperId(paperId);
        record.setPaperName(paper.getPaperName());
        record.setStartTime(LocalDateTime.now());
        record.setPassScore(paper.getPassScore());
        record.setStatus(ExamRecord.STATUS_IN_PROGRESS);
        record.setTotalScore(BigDecimal.ZERO);
        this.save(record);

        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitExam(Long examRecordId) {
        ExamRecord record = this.getById(examRecordId);
        if (record == null) {
            throw new IllegalArgumentException("考试记录不存在");
        }
        if (!ExamRecord.STATUS_IN_PROGRESS.equals(record.getStatus())) {
            throw new IllegalArgumentException("考试已提交，请勿重复提交");
        }

        record.setSubmitTime(LocalDateTime.now());
        if (record.getStartTime() != null) {
            long durationMinutes = Duration.between(record.getStartTime(), record.getSubmitTime()).toMinutes();
            record.setDuration((int) Math.min(durationMinutes, Integer.MAX_VALUE));
        }
        record.setStatus(ExamRecord.STATUS_SUBMITTED);
        this.updateById(record);

        autoGrade(examRecordId);
    }

    @Override
    public ExamRecord getDetail(Long id) {
        ExamRecord record = this.getById(id);
        if (record != null) {
            List<UserAnswer> userAnswers = userAnswerService.getByExamRecordId(id);
            if (!userAnswers.isEmpty()) {
                List<Long> questionIds = userAnswers.stream()
                        .map(UserAnswer::getQuestionId)
                        .collect(Collectors.toList());
                
                Map<Long, QuestionBank> questionMap = questionBankService.listByIds(questionIds).stream()
                        .collect(Collectors.toMap(QuestionBank::getId, q -> q));
                
                userAnswers.forEach(ua -> ua.setQuestion(questionMap.get(ua.getQuestionId())));
            }
            record.setUserAnswers(userAnswers);
        }
        return record;
    }

    @Override
    public Page<ExamRecord> pageMyRecords(Page<ExamRecord> page, Long userId) {
        return this.page(page, new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getUserId, userId)
                .orderByDesc(ExamRecord::getCreateTime));
    }

    @Override
    public Page<ExamRecord> pageAllRecords(Page<ExamRecord> page, Long paperId, Long userId, String status) {
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<ExamRecord>()
                .eq(paperId != null, ExamRecord::getPaperId, paperId)
                .eq(userId != null, ExamRecord::getUserId, userId)
                .eq(StringUtils.hasText(status), ExamRecord::getStatus, status)
                .orderByDesc(ExamRecord::getCreateTime);

        Page<ExamRecord> resultPage = this.page(page, wrapper);

        if (!resultPage.getRecords().isEmpty()) {
            List<Long> userIds = resultPage.getRecords().stream()
                    .map(ExamRecord::getUserId)
                    .distinct()
                    .collect(Collectors.toList());

            Map<Long, User> userMap = userService.listByIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));

            resultPage.getRecords().forEach(record -> {
                User user = userMap.get(record.getUserId());
                if (user != null) {
                    record.setRealName(user.getRealName());
                    record.setUsername(user.getUsername());
                }
            });
        }

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoGrade(Long examRecordId) {
        ExamRecord record = this.getById(examRecordId);
        if (record == null) {
            throw new IllegalArgumentException("考试记录不存在");
        }

        ExamPaper paper = examPaperService.getById(record.getPaperId());
        if (paper == null) {
            throw new IllegalArgumentException("试卷不存在");
        }

        List<ExamPaperQuestion> paperQuestions = examPaperQuestionService.list(
                new LambdaQueryWrapper<ExamPaperQuestion>()
                        .eq(ExamPaperQuestion::getPaperId, record.getPaperId())
        );

        if (paperQuestions.isEmpty()) {
            record.setStatus(ExamRecord.STATUS_GRADED);
            record.setTotalScore(BigDecimal.ZERO);
            record.setIsPassed(0);
            this.updateById(record);
            return;
        }

        List<Long> questionIds = paperQuestions.stream()
                .map(ExamPaperQuestion::getQuestionId)
                .collect(Collectors.toList());

        Map<Long, QuestionBank> questionMap = questionBankService.listByIds(questionIds).stream()
                .collect(Collectors.toMap(QuestionBank::getId, q -> q));

        Map<Long, BigDecimal> scoreMap = paperQuestions.stream()
                .collect(Collectors.toMap(
                        ExamPaperQuestion::getQuestionId,
                        ExamPaperQuestion::getScore,
                        (v1, v2) -> v1
                ));

        List<UserAnswer> userAnswers = userAnswerService.getByExamRecordId(examRecordId);
        Map<Long, UserAnswer> userAnswerMap = userAnswers.stream()
                .collect(Collectors.toMap(UserAnswer::getQuestionId, ua -> ua, (v1, v2) -> v1));

        BigDecimal totalScore = BigDecimal.ZERO;

        for (Long questionId : questionIds) {
            QuestionBank question = questionMap.get(questionId);
            if (question == null) continue;

            UserAnswer userAnswer = userAnswerMap.get(questionId);
            if (userAnswer == null) {
                userAnswer = new UserAnswer();
                userAnswer.setExamRecordId(examRecordId);
                userAnswer.setQuestionId(questionId);
                userAnswer.setCorrectAnswer(question.getCorrectAnswer());
                userAnswer.setIsCorrect(0);
                userAnswer.setScore(BigDecimal.ZERO);
                userAnswer.setFullScore(scoreMap.getOrDefault(questionId, BigDecimal.ONE));
                userAnswerService.save(userAnswer);
                continue;
            }

            userAnswer.setCorrectAnswer(question.getCorrectAnswer());
            userAnswer.setFullScore(scoreMap.getOrDefault(questionId, BigDecimal.ONE));

            boolean isCorrect = checkAnswer(question, userAnswer.getUserAnswer());
            userAnswer.setIsCorrect(isCorrect ? 1 : 0);
            userAnswer.setScore(isCorrect ? userAnswer.getFullScore() : BigDecimal.ZERO);

            if (isCorrect) {
                totalScore = totalScore.add(userAnswer.getFullScore());
            }

            userAnswerService.updateById(userAnswer);
        }

        record.setTotalScore(totalScore);
        record.setIsPassed(totalScore.compareTo(record.getPassScore()) >= 0 ? 1 : 0);
        record.setStatus(ExamRecord.STATUS_GRADED);
        this.updateById(record);
    }

    private boolean checkAnswer(QuestionBank question, String userAnswer) {
        if (!StringUtils.hasText(userAnswer)) {
            return false;
        }

        String correctAnswer = question.getCorrectAnswer();
        if (!StringUtils.hasText(correctAnswer)) {
            return false;
        }

        String userAnswerTrim = userAnswer.trim().toUpperCase();
        String correctAnswerTrim = correctAnswer.trim().toUpperCase();

        if (QuestionBank.TYPE_MULTIPLE.equals(question.getQuestionType())) {
            List<String> userOptions = Arrays.stream(userAnswerTrim.split("[,，]"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .sorted()
                    .collect(Collectors.toList());

            List<String> correctOptions = Arrays.stream(correctAnswerTrim.split("[,，]"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .sorted()
                    .collect(Collectors.toList());

            return userOptions.equals(correctOptions);
        } else {
            return userAnswerTrim.equals(correctAnswerTrim);
        }
    }
}
