package com.devstudy.generation;

import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class OpenAiStudyGenerator {

    private final RestClient restClient;
    private final GenerationService generationService;
    private final JsonMapper jsonMapper;
    private final String apiKey;
    private final String model;

    private static final Logger log = LoggerFactory.getLogger(OpenAiStudyGenerator.class);

    public OpenAiStudyGenerator(
            GenerationService generationService,
            JsonMapper jsonMapper,
            @Value("${openai.api-key:}") String apiKey,
            @Value("${openai.model:gpt-6.3-astra}") String model) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com")
                .build();
        this.generationService = generationService;
        this.jsonMapper = jsonMapper;
        this.apiKey = apiKey;
        this.model = model;
    }

    public GenerationResult generate() throws IOException {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("OpenAI API 키를 설정해 주세요.");
        }

        log.info("[프롬프트] 로딩 시작");
        String prompt = generationService.buildDailyStudyPrompt();

        log.info("[API 호출] OpenAI 요청 시작. model={}", model);
        String responseBody = restClient.post()
                .uri("/v1/responses")
                .headers(headers -> headers.setBearerAuth(apiKey))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "model", model,
                        "input", prompt,
                        "text", Map.of("format", Map.of("type", "json_object"))))
                .retrieve()
                .body(String.class);

        if (responseBody == null || responseBody.isBlank()) {
            throw new IllegalStateException("OpenAI API 응답이 비어 있습니다.");
        }

        log.info("[응답 추출] OpenAI 응답 수신, 학습 자료 JSON 추출 시작");
        JsonNode response = jsonMapper.readTree(responseBody);
        String generatedJson = extractGeneratedJson(response);

        log.info("[검증] 학습 자료 JSON 파싱 및 검증 시작");
        GenerationResult result = generationService.parseAndValidate(generatedJson);
        log.info("[검증] 완료");

        return result;
    }

    private String extractGeneratedJson(JsonNode response) {
        String status = response.path("status").asString("");

        if (!"completed".equals(status)) {
            throw new IllegalStateException("OpenAI 응답이 완료되지 않았습니다. " + status);
        }

        StringBuilder generatedText = new StringBuilder();

        for (JsonNode item : response.path("output")) {
            if (!"message".equals(item.path("type").asString(""))) {
                continue;
            }

            for (JsonNode part : item.path("content")) {
                String type = part.path("type").asString("");

                if ("refusal".equals(type)) {
                    throw new IllegalStateException("OpenAI가 학습 자료 생성을 거절했습니다.");
                }

                if ("output_text".equals(type)) {
                    generatedText.append(part.path("text").asString(""));
                }
            }
        }

        if (generatedText.toString().isBlank()) {
            throw new IllegalStateException("OpenAI 응답에 생성된 JSON이 없습니다.");
        }

        return generatedText.toString();
    }
}