package com.devstudy.generation;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.devstudy.quiz.Quiz;
import com.devstudy.quiz.QuizOption;
import com.devstudy.study.service.DailyStudyCreationService;
import com.devstudy.study.service.DailyStudyQueryService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "RUN_OPENAI_TEST", matches = "true")
class OpenAiStudyGeneratorTest {

    @Autowired
    private DailyStudyCreationService creationService;

    @Autowired
    private DailyStudyQueryService queryService;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void generatesSavesAndReloadsDailyStudy() throws IOException {
        LocalDate studyDate = LocalDate.of(2099, 1, 2);

        GenerationResult generated = creationService.generateAndSave(studyDate);

        System.out.println("[DB 반영] SQL 반영 및 영속성 컨텍스트 초기화");
        entityManager.flush();
        entityManager.clear();

        System.out.println("[DB 재조회] 날짜=" + studyDate);
        GenerationResult loaded = queryService.findByStudyDate(studyDate)
                .orElseThrow(() -> new AssertionError("저장한 학습 자료를 찾지 못했습니다."));

        GenerationResult expected = new GenerationResult(
                sortOptions(generated.developmentStudy()),
                sortOptions(generated.userStudy()),
                generated.developmentTerm());

        assertEquals(expected, loaded, "생성한 자료와 DB에서 다시 조회한 자료가 다릅니다.");
    }

    private GenerationResult.StudyContent sortOptions(GenerationResult.StudyContent study) {
        Quiz quiz = study.quiz();

        var options = quiz.options().stream()
                .sorted(Comparator.comparingInt(QuizOption::id))
                .toList();

        return new GenerationResult.StudyContent(
                study.topic(),
                study.conceptKey(),
                study.description(),
                new Quiz(quiz.question(), options, quiz.correctOptionId()));
    }
}