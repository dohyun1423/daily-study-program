package com.devstudy.study;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.devstudy.generation.GenerationResult;
import com.devstudy.generation.GenerationService;

@Controller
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

}