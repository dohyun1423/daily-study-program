package com.devstudy.generation;
// 문제생성 로직 -> api 호출

import tools.jackson.databind.json.JsonMapper;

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

        validator.validateQuiz(result.developmentStudy().quiz());
        validator.validateQuiz(result.userStudy().quiz());

        return result;
    }
}
