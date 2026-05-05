package com.employee.training.service;

import com.employee.training.entity.QuestionBank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DisplayName("自动判分逻辑测试")
class AutoGradeTest {

    @Test
    @DisplayName("单选题判分测试 - 正确答案")
    void testSingleChoice_Correct() {
        QuestionBank question = createQuestion(QuestionBank.TYPE_SINGLE, "B");
        assertTrue(checkAnswer(question, "B"), "答案B应该是正确的");
        assertTrue(checkAnswer(question, "b"), "答案b(小写)也应该是正确的");
        assertTrue(checkAnswer(question, " B "), "带空格的答案也应该是正确的");
    }

    @Test
    @DisplayName("单选题判分测试 - 错误答案")
    void testSingleChoice_Wrong() {
        QuestionBank question = createQuestion(QuestionBank.TYPE_SINGLE, "B");
        assertFalse(checkAnswer(question, "A"), "答案A应该是错误的");
        assertFalse(checkAnswer(question, "C"), "答案C应该是错误的");
        assertFalse(checkAnswer(question, ""), "空答案应该是错误的");
        assertFalse(checkAnswer(question, null), "null答案应该是错误的");
    }

    @Test
    @DisplayName("判断题判分测试 - 正确答案")
    void testJudge_Correct() {
        QuestionBank question = createQuestion(QuestionBank.TYPE_JUDGE, "对");
        assertTrue(checkAnswer(question, "对"), "答案'对'应该是正确的");
        assertTrue(checkAnswer(question, " 对 "), "带空格的答案也应该是正确的");

        QuestionBank question2 = createQuestion(QuestionBank.TYPE_JUDGE, "错");
        assertTrue(checkAnswer(question2, "错"), "答案'错'应该是正确的");
    }

    @Test
    @DisplayName("判断题判分测试 - 错误答案")
    void testJudge_Wrong() {
        QuestionBank question = createQuestion(QuestionBank.TYPE_JUDGE, "对");
        assertFalse(checkAnswer(question, "错"), "答案'错'应该是错误的");
        assertFalse(checkAnswer(question, "A"), "答案A应该是错误的");
    }

    @Test
    @DisplayName("多选题判分测试 - 正确答案")
    void testMultipleChoice_Correct() {
        QuestionBank question = createQuestion(QuestionBank.TYPE_MULTIPLE, "A,B,D");
        
        assertTrue(checkAnswer(question, "A,B,D"), "答案A,B,D应该是正确的");
        assertTrue(checkAnswer(question, "A,D,B"), "顺序不同的答案也应该是正确的");
        assertTrue(checkAnswer(question, "a,b,d"), "小写答案也应该是正确的");
        assertTrue(checkAnswer(question, "A，B，D"), "中文逗号分隔也应该是正确的");
        assertTrue(checkAnswer(question, " A , B , D "), "带空格的答案也应该是正确的");
    }

    @Test
    @DisplayName("多选题判分测试 - 错误答案")
    void testMultipleChoice_Wrong() {
        QuestionBank question = createQuestion(QuestionBank.TYPE_MULTIPLE, "A,B,D");
        
        assertFalse(checkAnswer(question, "A,B"), "缺少选项D应该是错误的");
        assertFalse(checkAnswer(question, "A,B,C,D"), "多了选项C应该是错误的");
        assertFalse(checkAnswer(question, "A,C"), "完全错误的选项应该是错误的");
        assertFalse(checkAnswer(question, ""), "空答案应该是错误的");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "SINGLE | A | A | true",
            "SINGLE | B | A | false",
            "SINGLE | C | c | true",
            "JUDGE | 对 | 对 | true",
            "JUDGE | 错 | 对 | false",
            "MULTIPLE | A,B | A,B | true",
            "MULTIPLE | A,B | B,A | true",
            "MULTIPLE | A,B,C | A,B | false"
    })
    @DisplayName("参数化测试 - 各种类型题目判分")
    void testParameterizedGrading(String type, String correct, String user, boolean expected) {
        QuestionBank question = createQuestion(type, correct);
        assertEquals(expected, checkAnswer(question, user), 
            String.format("类型:%s, 正确答案:%s, 用户答案:%s, 预期结果:%s", type, correct, user, expected));
    }

    @Test
    @DisplayName("测试边界情况 - 空答案")
    void testEdgeCase_EmptyAnswer() {
        QuestionBank singleQuestion = createQuestion(QuestionBank.TYPE_SINGLE, "A");
        assertFalse(checkAnswer(singleQuestion, ""), "单选题空答案应该错误");
        assertFalse(checkAnswer(singleQuestion, "   "), "单选题空白答案应该错误");
        assertFalse(checkAnswer(singleQuestion, null), "单选题null答案应该错误");

        QuestionBank multiQuestion = createQuestion(QuestionBank.TYPE_MULTIPLE, "A,B");
        assertFalse(checkAnswer(multiQuestion, ""), "多选题空答案应该错误");
        assertFalse(checkAnswer(multiQuestion, ","), "多选题只有逗号应该错误");
    }

    @Test
    @DisplayName("测试边界情况 - 空正确答案")
    void testEdgeCase_EmptyCorrectAnswer() {
        QuestionBank question = new QuestionBank();
        question.setQuestionType(QuestionBank.TYPE_SINGLE);
        question.setCorrectAnswer("");
        
        assertFalse(checkAnswer(question, "A"), "正确答案为空时，任何用户答案都应该错误");
    }

    private QuestionBank createQuestion(String type, String correctAnswer) {
        QuestionBank question = new QuestionBank();
        question.setQuestionType(type);
        question.setCorrectAnswer(correctAnswer);
        return question;
    }

    private boolean checkAnswer(QuestionBank question, String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return false;
        }

        String correctAnswer = question.getCorrectAnswer();
        if (correctAnswer == null || correctAnswer.trim().isEmpty()) {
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
