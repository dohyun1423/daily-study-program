package com.devstudy.study;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.server.ResponseStatusException;

import com.devstudy.generation.GenerationResult;
import com.devstudy.study.service.DailyStudyCreationService;
import com.devstudy.study.service.DailyStudyQueryService;

@Controller
@SessionAttributes("quizProgress")
public class StudyController {

    private final DailyStudyQueryService dailyStudyQueryService;
    private final DailyStudyCreationService dailyStudyCreationService;

    public StudyController(
            DailyStudyQueryService dailyStudyQueryService,
            DailyStudyCreationService dailyStudyCreationService) {
        this.dailyStudyQueryService = dailyStudyQueryService;
        this.dailyStudyCreationService = dailyStudyCreationService;
    }

    @GetMapping("/study")
    public String showStudy(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requestedDate,
            Model model) throws IOException {

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate studyDate = requestedDate == null ? today : requestedDate;

        if (studyDate.isAfter(today)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "미래 날짜의 학습 자료는 열 수 없습니다.");
        }

        GenerationResult study;
        if (studyDate.equals(today)) {
            study = dailyStudyCreationService.findOrCreate(studyDate);
        } else {
            study = loadStudy(studyDate);
        }

        return renderStudy(study, progressFor(studyDate, model), model);
    }

    @PostMapping("/study/answer")
    public String checkDevelopmentAnswer(
            @RequestParam("studyDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate studyDate,
            @RequestParam("selectedOptionId") Integer selectedOptionId,
            Model model) {

        GenerationResult study = loadStudy(studyDate);
        QuizProgress previous = progressFor(studyDate, model);

        boolean correct = study.developmentStudy().quiz()
                .correctOptionId().equals(selectedOptionId);

        QuizProgress updated = new QuizProgress(
                studyDate,
                new Answer(selectedOptionId, correct),
                previous.user());

        return renderStudy(study, updated, model);
    }

    @PostMapping("/study/prepare")
    public ResponseEntity<Void> prepareTodayStudy(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate studyDate) throws IOException {

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        if (!today.equals(studyDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "달력을 새로고침하고 오늘 날짜를 선택해 주세요.");
        }

        dailyStudyCreationService.findOrCreate(studyDate);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/study/user/answer")
    public String checkUserStudyAnswer(
            @RequestParam("studyDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate studyDate,
            @RequestParam("selectedOptionId") Integer selectedOptionId,
            Model model) {

        GenerationResult study = loadStudy(studyDate);
        QuizProgress previous = progressFor(studyDate, model);

        boolean correct = study.userStudy().quiz()
                .correctOptionId().equals(selectedOptionId);

        QuizProgress updated = new QuizProgress(
                studyDate,
                previous.development(),
                new Answer(selectedOptionId, correct));

        return renderStudy(study, updated, model);
    }

    private GenerationResult loadStudy(LocalDate studyDate) {
        return dailyStudyQueryService.findByStudyDate(studyDate)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "해당 날짜의 학습 자료가 없습니다."));
    }

    private QuizProgress progressFor(LocalDate studyDate, Model model) {
        if (model.getAttribute("quizProgress") instanceof QuizProgress progress
                && studyDate.equals(progress.studyDate())) {
            return progress;
        }

        return new QuizProgress(studyDate, null, null);
    }

    private String renderStudy(
            GenerationResult study, QuizProgress progress, Model model) {

        model.addAttribute("study", study);
        model.addAttribute("studyDate", progress.studyDate());
        model.addAttribute("quizProgress", progress);

        if (progress.development() != null) {
            model.addAttribute("developmentSelectedOptionId",
                    progress.development().selectedOptionId());
            model.addAttribute("developmentCorrect", progress.development().correct());
        }

        if (progress.user() != null) {
            model.addAttribute("userSelectedOptionId", progress.user().selectedOptionId());
            model.addAttribute("userCorrect", progress.user().correct());
        }

        return "study";
    }

    private record Answer(Integer selectedOptionId, boolean correct) {}

    private record QuizProgress(LocalDate studyDate, Answer development, Answer user) {}
}
