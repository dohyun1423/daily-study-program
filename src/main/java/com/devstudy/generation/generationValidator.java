package com.devstudy.generation;
// api 출력값 검증 로직

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.devstudy.quiz.Quiz;
import com.devstudy.quiz.QuizOption;

@Component
public class GenerationValidator {
    private static final String CONCEPT_KEY_REGEX =
        "[a-z0-9]+(?:-[a-z0-9]+)*\\.[a-z0-9]+(?:-[a-z0-9]+)*";

    public void validateQuiz(Quiz quiz){
            
        validateQuizFields(quiz);

        Set<Integer> optionIds = validateOptions(quiz.options());

        validateCorrectOptionReference(quiz.correctOptionId(), optionIds);    

    }
    // 필드 조건
    private void validateQuizFields(Quiz quiz){     
        // 검증 조건 1 - 퀴즈가 있음
        if(quiz == null) {
            throw new IllegalArgumentException("퀴즈가 없습니다.");
        }
        // 검증 조건 2 - 질문이 있음
        if(quiz.question() == null || quiz.question().isBlank()){
            throw new IllegalArgumentException("질문이 비어있습니다.");
        }
        // 검증 조건 3 - 선지가 모두 있고 정확히 4개
        if (quiz.options() == null || quiz.options().size() != 4) {
            throw new IllegalArgumentException("선지는 정확히 4개여야 합니다.");
        }
        // 검증 조건 4 - 정답선지 id가 있어야함
        if (quiz.correctOptionId() == null) {
            throw new IllegalArgumentException("정답 선지 ID가 없습니다.");
        }
    }
    // 선지별 검증
    private Set<Integer> validateOptions(List<QuizOption> options){     
        // 검증 조건 5 - 각 선지별 검증
        Set<Integer> optionIds = new HashSet<>();
        Set<String> optionTexts = new HashSet<>();

        for (QuizOption option : options) {
            if (option == null) {
                throw new IllegalArgumentException("선지가 비어 있습니다.");
            }

            Integer optionId = option.id();
            if (optionId == null || optionId < 1 || optionId > 4) {
                throw new IllegalArgumentException("선지 ID는 1부터 4까지여야 합니다.");
            }

            if (!optionIds.add(optionId)) {
                throw new IllegalArgumentException("중복된 선지 ID입니다: " + optionId);
            }

            String optionText = option.text();
            if (optionText == null || optionText.isBlank()) {
                throw new IllegalArgumentException("선지 문구가 비어 있습니다: " + optionId);
            }

            if (!optionTexts.add(optionText.strip())) {
                throw new IllegalArgumentException("중복된 선지 문구입니다: " + optionText);
            }

            if (option.explanation() == null || option.explanation().isBlank()) {
                throw new IllegalArgumentException("선지 해설이 비어 있습니다: " + optionId);
            }
        }

        return optionIds;
    }
    // optionid 검증
    private void validateCorrectOptionReference(Integer correctOptionId, Set<Integer> optionIds){
        if (!optionIds.contains(correctOptionId)) {
            throw new IllegalArgumentException("정답 ID에 해당하는 선지가 없습니다.");
        }
    }
    // result 관련 검증
    public void validateResult(GenerationResult result){            
        if(result == null){
            throw new IllegalArgumentException("생성 결과가 없습니다.");
        }

        validateStudyContent(result.developmentStudy(), "개발 학습");
        validateStudyContent(result.userStudy(), "사용자 학습");
        validateDevelopmentTerm(result.developmentTerm());
    }
    // result 개인학습 주제칸 검증 - validateResult에 사용
    private void validateStudyContent(GenerationResult.StudyContent content, String label){ 
        // 전체 null 검증
        if(content == null){
            throw new IllegalArgumentException(label + " 항목이 없습니다.");
        }
        // 주제 null검증
        if (content.topic() == null || content.topic().isBlank()) {
            throw new IllegalArgumentException(label + " 주제가 비어 있습니다.");
        }
        // description 검증
        if (content.description() == null || content.description().isBlank()) {
            throw new IllegalArgumentException(label + " 설명이 비어 있습니다.");
        }
        // concept key 검증
        if (content.conceptKey() == null || content.conceptKey().isBlank()) {
            throw new IllegalArgumentException(label + " 개념키가 비어 있습니다.");
        }
        // 개념키 형식 검증
        if (!content.conceptKey().matches(CONCEPT_KEY_REGEX)) {
            throw new IllegalArgumentException(label + " 개념키 형식이 올바르지 않습니다.");
        }

        validateQuiz(content.quiz());
    }
    // result의 quiz option 항목 검증
    private void validateDevelopmentTerm(GenerationResult.DevelopmentTerm term) {   
        if (term == null) {
            throw new IllegalArgumentException("개발 용어 항목이 없습니다.");
        }
        // 단어 null
        if (term.term() == null || term.term().isBlank()) {
            throw new IllegalArgumentException("개발 용어명이 비어 있습니다.");
        }
        // 용어 구분 짓는 키 없음
        if (term.conceptKey() == null || term.conceptKey().isBlank()) {
            throw new IllegalArgumentException("개발 용어 개념키가 비어 있습니다.");
        }
        // 설명 비어있음
        if (term.description() == null || term.description().isBlank()) {
            throw new IllegalArgumentException("개발 용어 설명이 비어 있습니다.");
        }
        // 개념키 형식 검증
        if (!term.conceptKey().matches(CONCEPT_KEY_REGEX)) {
            throw new IllegalArgumentException("개발 용어 개념키 형식이 올바르지 않습니다.");
        }
    }
}


/* json 검증항목
| 검증 항목 | 통과 조건 |

1. | 필수 항목과 타입    | 세 묶음이 모두 있고, 필수 문자열은 `null`이나 공백만 있는 값이 아님. 선지 ID와 정답 ID는 정수 |
2. | 선지 개수와 ID     | 각 퀴즈에 선지가 정확히 4개 있고, ID `1`, `2`, `3`, `4`가 한 번씩 등장 |
3. | 정답 참조          | `correctOptionId`가 **같은 퀴즈의** `options` 안에 존재 |
4. | 선지 내용 중복      | 각 퀴즈에서 앞뒤 공백을 제거한 선지 문구가 서로 다름 |
5. | 개념키 형식        | 예시처럼 소문자와 점, 하이픈을 쓰는 일정한 형식을 정하고 적용 |
6. | 요청 주제 일치     | 미리 선정한 개념키가 있다면 API가 돌려준 키와 일치 |
*/

