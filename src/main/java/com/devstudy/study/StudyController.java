package com.devstudy.study;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.devstudy.generation.GenerationResult;
import com.devstudy.generation.GenerationService;

@Controller
@SessionAttributes({
    "developmentSelectedOptionId",
    "developmentCorrect",
    "userSelectedOptionId",
    "userCorrect"
})
public class StudyController {
    private final GenerationService generationService;

    public StudyController(GenerationService generationService){
        this.generationService = generationService;
    }

    @GetMapping("/study")
    public String showStudy(Model model) throws IOException {
        GenerationResult result = generationService.GenerationDailyStudy();

        model.addAttribute("study", result);

        return "study";
    }

    @PostMapping("/study/answer")
    public String checkDevelopmentAnswer( @RequestParam("selectedOptionId") Integer selectedOptionId, Model model) throws IOException {

        GenerationResult result = generationService.GenerationDailyStudy();

        Integer correctOptionId =
                result.developmentStudy().quiz().correctOptionId();

        boolean isCorrect = correctOptionId.equals(selectedOptionId);

        model.addAttribute("study", result);
        model.addAttribute("developmentCorrect", isCorrect);
        model.addAttribute("developmentSelectedOptionId", selectedOptionId);

        return "study";
    }

    @PostMapping("/study/user/answer")
    public String checkUserStudyAnswer( @RequestParam("selectedOptionId") Integer selectedOptionId, Model model) throws IOException {

        GenerationResult result = generationService.GenerationDailyStudy();

        Integer correctOptionId =
                result.userStudy().quiz().correctOptionId();

        boolean isCorrect = correctOptionId.equals(selectedOptionId);

        model.addAttribute("study", result);
        model.addAttribute("userCorrect", isCorrect);
        model.addAttribute("userSelectedOptionId", selectedOptionId);

        return "study";
    }
}