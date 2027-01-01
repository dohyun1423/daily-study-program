package com.devstudy.study.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devstudy.generation.GenerationResult;
import com.devstudy.quiz.Quiz;
import com.devstudy.quiz.QuizOption;
import com.devstudy.study.entity.DailyStudy;
import com.devstudy.study.entity.DevelopmentTerm;
import com.devstudy.study.entity.QuizEntity;
import com.devstudy.study.entity.StudyContent;
import com.devstudy.study.entity.StudyContent.StudyType;
import com.devstudy.study.repository.DailyStudyRepository;
import com.devstudy.study.repository.DevelopmentTermRepository;
import com.devstudy.study.repository.QuizOptionRepository;
import com.devstudy.study.repository.QuizRepository;
import com.devstudy.study.repository.StudyContentRepository;

@Service
public class DailyStudyQueryService {

    private final DailyStudyRepository dailyStudyRepository;
    private final StudyContentRepository studyContentRepository;
    private final QuizRepository quizRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final DevelopmentTermRepository developmentTermRepository;

    public DailyStudyQueryService(
            DailyStudyRepository dailyStudyRepository,
            StudyContentRepository studyContentRepository,
            QuizRepository quizRepository,
            QuizOptionRepository quizOptionRepository,
            DevelopmentTermRepository developmentTermRepository) {
        this.dailyStudyRepository = dailyStudyRepository;
        this.studyContentRepository = studyContentRepository;
        this.quizRepository = quizRepository;
        this.quizOptionRepository = quizOptionRepository;
        this.developmentTermRepository = developmentTermRepository;
    }

    @Transactional(readOnly = true)
    public boolean hasStudyOn(LocalDate date) {
        return dailyStudyRepository.existsByStudyDate(date);
    }

    @Transactional(readOnly = true)
    public Optional<GenerationResult> findByStudyDate(LocalDate studyDate) {
        return dailyStudyRepository.findByStudyDate(studyDate)
                .map(this::loadStudyResult);
    }

    @Transactional(readOnly = true)
    public Set<LocalDate> findStudyDates(YearMonth month) {
        return Set.copyOf(dailyStudyRepository.findStudyDatesBetween(
                month.atDay(1),
                month.atEndOfMonth()));
    }

    private GenerationResult loadStudyResult(DailyStudy dailyStudy) {
        Long dailyStudyId = dailyStudy.getId();

        List<StudyContent> contents =
                studyContentRepository.findAllByDailyStudy_Id(dailyStudyId);

        StudyContent development = findContent(contents, StudyType.DEVELOPMENT);
        StudyContent user = findContent(contents, StudyType.USER);

        DevelopmentTerm term = developmentTermRepository
                .findByDailyStudy_Id(dailyStudyId)
                .orElseThrow(() -> new IllegalStateException(
                        "개발 용어가 누락된 학습 자료입니다. ID: " + dailyStudyId));

        return new GenerationResult(
                toStudyContent(development),
                toStudyContent(user),
                new GenerationResult.DevelopmentTerm(
                        term.getTerm(),
                        term.getConceptKey(),
                        term.getDescription()));
    }

    private StudyContent findContent(
            List<StudyContent> contents, StudyType studyType) {
        return contents.stream()
                .filter(content -> content.getStudyType() == studyType)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "학습 내용이 누락됐습니다. 유형: " + studyType));
    }

    private GenerationResult.StudyContent toStudyContent(StudyContent content) {
        QuizEntity quizEntity = quizRepository.findByStudyContent_Id(content.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "퀴즈가 누락됐습니다. 학습 내용 ID: " + content.getId()));

        List<QuizOption> options = quizOptionRepository
                .findAllByQuiz_IdOrderByOptionNumberAsc(quizEntity.getId())
                .stream()
                .map(option -> new QuizOption(
                        option.getOptionNumber(),
                        option.getText(),
                        option.getExplanation()))
                .toList();

        Quiz quiz = new Quiz(
                quizEntity.getQuestion(),
                options,
                quizEntity.getCorrectOptionNumber());

        return new GenerationResult.StudyContent(
                content.getTopic(),
                content.getConceptKey(),
                content.getDescription(),
                quiz);
    }
}
