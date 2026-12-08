package com.devstudy.generation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.devstudy.quiz.Quiz;

import tools.jackson.databind.json.JsonMapper;

public class GenerationServiceTest {
    // json 호출 함수
    private GenerationResult loadSampleResult() throws IOException {
        String sampleJson = Files.readString(
                Path.of("src/test/resources/sample-generation.json")
        );

        var service = new GenerationService(
                JsonMapper.builder().build(),
                new GenerationValidator()
        );

        return service.parseAndValidate(sampleJson);
    }
    // 항목별로 오류 검증하는지 테스트
    @Test
    void parsesSampleGenerationJson() throws IOException {
        GenerationResult result = loadSampleResult();

        assertEquals(2, result.developmentStudy().quiz().correctOptionId());
    }
    
    // quiz가 null일때 테스트
    @Test
    void rejectsNullQuiz() {
        var validator = new GenerationValidator();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateQuiz(null));
    }
    
    // quiz의 질문만 null일때 검증되는지 테스트
    @Test
    void rejectsBlankQuestion() throws IOException {

        Quiz normalQuiz = loadSampleResult().developmentStudy().quiz();

        Quiz blankQuestionQuiz = new Quiz(
            "   ",                        // 질문에 공백 3개
            normalQuiz.options(),         // 정상 선지 4개
            normalQuiz.correctOptionId()   // 정상 정답 ID
        );

        var validator = new GenerationValidator();
        
        assertThrows(IllegalArgumentException.class,
                () -> validator.validateQuiz(blankQuestionQuiz));
    }
    
    // 선지가 네개여야하는 테스트
    @Test
    void rejectsWrongOptionCount() throws IOException {

        Quiz normalQuiz = loadSampleResult().developmentStudy().quiz();
        
        Quiz blankQuestionQuiz = new Quiz(
            normalQuiz.question(),                        
            normalQuiz.options().subList(0, 3), // 선지를 3개로 변환
            normalQuiz.correctOptionId()   
        );

        var validator = new GenerationValidator();
        
        assertThrows(IllegalArgumentException.class,
                () -> validator.validateQuiz(blankQuestionQuiz));
    }

    // 정답 ID 테스트
    @Test
    void rejectsMissCorrectOptionId() throws IOException {

        Quiz normalQuiz = loadSampleResult().developmentStudy().quiz();
        
        Quiz blankQuestionQuiz = new Quiz(
            normalQuiz.question(),     
            normalQuiz.options(),
            null  // 잘못된 정답 ID
        );

        var validator = new GenerationValidator();
        
        assertThrows(IllegalArgumentException.class,
                () -> validator.validateQuiz(blankQuestionQuiz));
    }
    @Test
    void rejectsNullGenerationResult() {
        var validator = new GenerationValidator();
        
        assertThrows(IllegalArgumentException.class,
            () -> validator.validateResult(null));
    }
    @Test
    void rejectsMissingDevelopmentStudy() throws IOException {
        GenerationResult normalResult = loadSampleResult();

        GenerationResult resultWithoutDevelopmentStudy = new GenerationResult(
                null,
                normalResult.userStudy(),
                normalResult.developmentTerm()
        );

        var validator = new GenerationValidator();

        var exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validateResult(resultWithoutDevelopmentStudy));

        assertEquals("개발 학습 항목이 없습니다.", exception.getMessage());
    }
    @Test
    void rejectsMissingUserStudy() throws IOException {
        GenerationResult normal = loadSampleResult();
        var result = new GenerationResult(
                normal.developmentStudy(),
                null,
                normal.developmentTerm()
        );
        var validator = new GenerationValidator();

        var exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validateResult(result));

        assertEquals("사용자 학습 항목이 없습니다.", exception.getMessage());
    }
    @Test
    void rejectsMissingDevelopmentTerm() throws IOException {
        GenerationResult normalResult = loadSampleResult();
        GenerationResult resultWithoutTerm = new GenerationResult(
                normalResult.developmentStudy(),
                normalResult.userStudy(),
                null
        );

        var validator = new GenerationValidator();

        var exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validateResult(resultWithoutTerm));

        assertEquals("개발 용어 항목이 없습니다.", exception.getMessage());
    }
}
