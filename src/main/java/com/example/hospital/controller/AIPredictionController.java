package com.example.hospital.controller;

import com.example.hospital.ai.DiseasePredictionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/doctor")
@PreAuthorize("hasRole('DOCTOR')")
public class AIPredictionController {

    private final DiseasePredictionService predictionService;

    public AIPredictionController(DiseasePredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping("/ai-prediction")
    public String showPredictionPage() {
        return "doctor/ai-prediction";
    }

    @PostMapping("/ai-prediction")
    public String predict(@RequestParam String symptoms, Model model) {
        String result = predictionService.predict(symptoms);
        model.addAttribute("result", result);
        model.addAttribute("symptoms", symptoms);
        return "doctor/ai-prediction";
    }
}
