package com.devstudy.study.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devstudy.generation.GenerationResult;
import com.devstudy.generation.GenerationValidator;
import com.devstudy.quiz.Quiz;
import com.devstudy.quiz.QuizOption;
import com.devstudy.study.entity.DailyStudy;
import com.devstudy.study.entity.DevelopmentTerm;
import com.devstudy.study.entity.QuizEntity;
import com.devstudy.study.entity.QuizOptionEntity;
import com.devstudy.study.entity.StudyContent;
import com.devstudy.study.entity.StudyContent.StudyType;
import com.devstudy.study.repository.DailyStudyRepository;
import com.devstudy.study.repository.DevelopmentTermRepository;
import com.devstudy.study.repository.QuizOptionRepository;
import com.devstudy.study.repository.QuizRepository;
import com.devstudy.study.repository.StudyContentRepository;

@Service
public class DailyStudySaveService {

    private final DailyStudyRepository dailyStudyRepository;
    private final StudyContentRepository studyContentRepository;
    private final QuizRepository quizRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final DevelopmentTermRepository developmentTermRepository;
    private final GenerationValidator validator;

    public DailyStudySaveService(
            DailyStudyRepository dailyStudyRepository,
            StudyContentRepository studyContentRepository,
            QuizRepository quizRepository,
            QuizOptionRepository quizOptionRepository,
            DevelopmentTermRepository developmentTermRepository,
            GenerationValidator validator) {

        this.dailyStudyRepository = dailyStudyRepository;
        this.studyContentRepository = studyContentRepository;
        this.quizRepository = quizRepository;
        this.quizOptionRepository = quizOptionRepository;
        this.developmentTermRepository = developmentTermRepository;
        this.validator = validator;
    }

    @Transactional
    public DailyStudy saveDailyStudy(
            LocalDate studyDate,
            GenerationResult result) {

        if (dailyStudyRepository.existsByStudyDate(studyDate)) {
            throw new IllegalStateException("이미 저장된 학습 자료입니다.");
        }

        validator.validateResult(result);

        // 하루치 학습 자료 생성
        DailyStudy dailyStudy =
                dailyStudyRepository.save(new DailyStudy(studyDate));

        // 개발 학습 저장
        saveStudyContent(
                dailyStudy,
                StudyType.DEVELOPMENT,
                result.developmentStudy());

        // 개인 학습 저장
        saveStudyContent(
                dailyStudy,
                StudyType.USER,
                result.userStudy());

        // 개발 용어 저장
        var term = result.developmentTerm();

        developmentTermRepository.save(
                new DevelopmentTerm(
                        dailyStudy,
                        term.term(),
                        term.conceptKey(),
                        term.description()));

        return dailyStudy;
    }

    private void saveStudyContent(
            DailyStudy dailyStudy,
            StudyType studyType,
            GenerationResult.StudyContent content) {

        // 학습 내용 저장
        StudyContent studyContent =
                studyContentRepository.save(
                        new StudyContent(
                                dailyStudy,
                                studyType,
                                content.topic(),
                                content.conceptKey(),
                                content.description()));

        // 퀴즈 저장
        Quiz quiz = content.quiz();

        QuizEntity quizEntity =
                quizRepository.save(
                        new QuizEntity(
                                studyContent,
                                quiz.question(),
                                quiz.correctOptionId()));

        // 선지 4개 저장
        for (QuizOption option : quiz.options()) {

            quizOptionRepository.save(
                    new QuizOptionEntity(
                            quizEntity,
                            option.id(),
                            option.text(),
                            option.explanation()));
        }
    }
}