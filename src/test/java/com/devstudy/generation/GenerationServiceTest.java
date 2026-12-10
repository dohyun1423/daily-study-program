package com.devstudy.generation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.devstudy.quiz.Quiz;
import com.devstudy.quiz.QuizOption;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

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
    // 개발학습 누락 테스트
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
    // 사용자 학습 누락 테스트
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
    @Test
    void rejectsBlankStudyTopic() throws IOException {
        GenerationResult normal = loadSampleResult();
        var study = normal.developmentStudy();
        var blankTopicStudy = new GenerationResult.StudyContent(
                "   ", study.conceptKey(), study.description(), study.quiz());
        var invalid = new GenerationResult(
                blankTopicStudy, normal.userStudy(), normal.developmentTerm());

        var validator = new GenerationValidator();
        var exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validateResult(invalid));

        assertEquals("개발 학습 주제가 비어 있습니다.", exception.getMessage());
    }

    @Test
    void rejectsInvalidDevelopmentTermConceptKey() throws IOException {
        GenerationResult normal = loadSampleResult();
        var term = normal.developmentTerm();
        var invalidTerm = new GenerationResult.DevelopmentTerm(
                term.term(), "HTTP Idempotency", term.description());
        var invalid = new GenerationResult(
                normal.developmentStudy(), normal.userStudy(), invalidTerm);

        var validator = new GenerationValidator();
        var exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validateResult(invalid));

        assertEquals("개발 용어 개념키 형식이 올바르지 않습니다.", exception.getMessage());
    }

    @Test
    void rejectsDuplicateOptionId() throws IOException {
        Quiz normal = loadSampleResult().developmentStudy().quiz();
        var options = new ArrayList<>(normal.options());
        var third = options.get(2);
        options.set(2, new QuizOption(2, third.text(), third.explanation()));
        var invalid = new Quiz(normal.question(), options, normal.correctOptionId());

        var validator = new GenerationValidator();
        var exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validateQuiz(invalid));

        assertEquals("중복된 선지 ID입니다: 2", exception.getMessage());
    }

    @Test
    void rejectsCorrectOptionIdNotInOptions() throws IOException {
        Quiz normal = loadSampleResult().developmentStudy().quiz();
        var invalid = new Quiz(normal.question(), normal.options(), 5);

        var validator = new GenerationValidator();
        var exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validateQuiz(invalid));

        assertEquals("정답 ID에 해당하는 선지가 없습니다.", exception.getMessage());
    }

    @Test
    void rejectsMissingDevelopmentTermInJson() throws IOException {
        String sample = Files.readString(
                Path.of("src/test/resources/sample-generation.json"));
        var mapper = JsonMapper.builder().build();
        var json = (ObjectNode) mapper.readTree(sample);
        json.remove("developmentTerm");
        var service = new GenerationService(mapper, new GenerationValidator());

        var exception = assertThrows(IllegalArgumentException.class,
                () -> service.parseAndValidate(json.toString()));

        assertEquals("개발 용어 항목이 없습니다.", exception.getMessage());
    }
}
