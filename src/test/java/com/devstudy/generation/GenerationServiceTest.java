package com.devstudy.generation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

public class GenerationServiceTest {
    // 항목별로 오류 검증하는지 테스트
    @Test
    void parsesSampleGenerationJson() throws IOException {
        String sampleJson = Files.readString(
                Path.of("src/test/resources/sample-generation.json")
        );

        var service = new GenerationService(
                JsonMapper.builder().build(),
                new GenerationValidator()
        );

        GenerationResult result = service.parseAndValidate(sampleJson);

        assertEquals(2, result.developmentStudy().quiz().correctOptionId());
    }
    // quiz가 null일때 테스트
    @Test
    void rejectsNullQuiz() {
        var validator = new GenerationValidator();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateQuiz(null));
    }
}
