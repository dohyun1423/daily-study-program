package com.devstudy.generation;
// 문제생성 로직 -> api 호출

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import tools.jackson.databind.json.JsonMapper;

@Service
public class GenerationService {
    private final JsonMapper jsonMapper;
    private final GenerationValidator validator;

    // 생성자
    public GenerationService(JsonMapper jsonMapper, GenerationValidator generationValidator){
        this.jsonMapper = jsonMapper;
        this.validator = generationValidator;
    }

    // JSON to record 객체 result 
    public GenerationResult parseAndValidate(String generatedJson) {
        GenerationResult result =
                jsonMapper.readValue(generatedJson, GenerationResult.class); // GenerationResult 클래스의 객체로 한번에 변환

        validator.validateResult(result);

        return result;
    }

    // json을 검증하고 출력
    public GenerationResult GenerationDailyStudy() throws IOException {
        // 예시파일 읽어오고 string으로 읽어옴
        String sampleJson = new ClassPathResource("samples/sample-generation.json").getContentAsString(StandardCharsets.UTF_8);
        // 문항 검증
        return parseAndValidate(sampleJson);
    }

    // 프롬프트 사용
    String buildDailyStudyPrompt() throws IOException {
        String promptTemplate = new ClassPathResource("prompt/daily-study.txt")
                .getContentAsString(StandardCharsets.UTF_8);

        String sampleJson = new ClassPathResource("samples/sample-generation.json")
                .getContentAsString(StandardCharsets.UTF_8);

        return promptTemplate.replace("{{SAMPLE_JSON}}", sampleJson);
    }
}
