package com.devstudy.study.service;

import java.io.IOException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.devstudy.generation.GenerationResult;
import com.devstudy.generation.GenerationService;
import com.devstudy.study.entity.DailyStudy;
import com.devstudy.study.repository.DailyStudyRepository;

@SpringBootTest
@Transactional
class DailyStudySaveServiceTest {

    @Autowired
    private GenerationService generationService;

    @Autowired
    private DailyStudySaveService dailyStudySaveService;

    @Autowired
    private DailyStudyRepository dailyStudyRepository;

    @Autowired
    private DailyStudyQueryService dailyStudyQueryService;

    @Test
    void savesSampleGeneration() throws IOException {

        LocalDate studyDate = LocalDate.of(2099, 1, 1);

        // 샘플 JSON 로딩 및 검증
        GenerationResult result = generationService.GenerationDailyStudy();

        // DB 저장
        DailyStudy saved = dailyStudySaveService.saveDailyStudy(studyDate, result);

        GenerationResult loaded = dailyStudyQueryService.findByStudyDate(studyDate).orElseThrow();

        // 저장 여부 확인
        assertNotNull(saved.getId());
        assertTrue(dailyStudyRepository.existsByStudyDate(studyDate));
        assertEquals(result, loaded);
    }
}
