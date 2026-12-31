package com.devstudy.study.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.devstudy.generation.GenerationResult;
import com.devstudy.generation.OpenAiStudyGenerator;
import com.devstudy.study.entity.DailyStudy;
import com.devstudy.study.repository.DailyStudyRepository;

@Service
public class DailyStudyCreationService {

    private static final Logger log =
            LoggerFactory.getLogger(DailyStudyCreationService.class);

    private final OpenAiStudyGenerator generator;
    private final DailyStudyRepository dailyStudyRepository;
    private final DailyStudySaveService saveService;
    private final DailyStudyQueryService dailyStudyQueryService;

    public DailyStudyCreationService(
            OpenAiStudyGenerator generator,
            DailyStudyRepository dailyStudyRepository,
            DailyStudySaveService saveService,
            DailyStudyQueryService dailyStudyQueryService) {
        this.generator = generator;
        this.dailyStudyRepository = dailyStudyRepository;
        this.saveService = saveService;
        this.dailyStudyQueryService = dailyStudyQueryService;
    }

    public GenerationResult generateAndSave(LocalDate studyDate) throws IOException {
        log.info("[날짜 확인] 날짜={}", studyDate);

        if (dailyStudyRepository.existsByStudyDate(studyDate)) {
            throw new IllegalStateException("이미 저장된 학습 자료입니다. 날짜=" + studyDate);
        }

        GenerationResult result = generator.generate();

        log.info("[DB 저장] 시작. 날짜={}", studyDate);
        DailyStudy saved = saveService.saveDailyStudy(studyDate, result);
        log.info("[DB 저장] ID 발급 확인. dailyStudyId={}", saved.getId());

        return result;
    }

    public synchronized GenerationResult findOrCreate(LocalDate studyDate) throws IOException {
        Optional<GenerationResult> savedStudy =
                dailyStudyQueryService.findByStudyDate(studyDate);

        if (savedStudy.isPresent()) {
            return savedStudy.get();
        }

        generateAndSave(studyDate);

        return dailyStudyQueryService.findByStudyDate(studyDate)
                .orElseThrow(() -> new IllegalStateException(
                        "저장한 학습 자료를 찾지 못했습니다. 날짜=" + studyDate));
    }
}