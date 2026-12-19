package com.example.hospital.ai;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Rule-based disease prediction engine.
 * In production, replace with a trained ML model (e.g., Weka, DL4J, or external Python API).
 */
@Service
public class DiseasePredictionService {

    // symptom keyword → disease + confidence
    private static final List<Rule> RULES = List.of(
        new Rule(List.of("fever", "cough", "cold", "runny nose"), "Common Cold / Flu", 0.85),
        new Rule(List.of("chest pain", "shortness of breath", "palpitation"), "Cardiac Issue", 0.80),
        new Rule(List.of("headache", "nausea", "light sensitivity", "vomiting"), "Migraine", 0.78),
        new Rule(List.of("frequent urination", "thirst", "fatigue", "weight loss"), "Diabetes", 0.82),
        new Rule(List.of("joint pain", "swelling", "stiffness", "inflammation"), "Arthritis", 0.75),
        new Rule(List.of("rash", "itching", "hives", "redness"), "Allergic Reaction", 0.77),
        new Rule(List.of("cough", "night sweats", "weight loss", "blood in sputum"), "Tuberculosis", 0.72),
        new Rule(List.of("sore throat", "difficulty swallowing", "fever", "tonsil"), "Tonsillitis", 0.80),
        new Rule(List.of("abdominal pain", "diarrhea", "nausea", "vomiting"), "Gastroenteritis", 0.79),
        new Rule(List.of("back pain", "leg numbness", "tingling"), "Lumbar Disc Issue", 0.70),
        new Rule(List.of("high fever", "muscle pain", "joint pain", "dengue"), "Dengue Fever", 0.83),
        new Rule(List.of("yellow skin", "jaundice", "dark urine", "liver"), "Hepatitis", 0.75),
        new Rule(List.of("breathlessness", "wheezing", "asthma", "cough"), "Asthma", 0.81),
        new Rule(List.of("anxiety", "panic", "sweating", "trembling"), "Anxiety Disorder", 0.73),
        new Rule(List.of("chest tightness", "hypertension", "headache", "dizziness"), "Hypertension", 0.78)
    );

    public String predict(String symptomsInput) {
        if (symptomsInput == null || symptomsInput.isBlank()) {
            return "Insufficient data for prediction";
        }

        String lower = symptomsInput.toLowerCase();
        String[] tokens = lower.split("[,\\s]+");
        Set<String> symptomSet = new HashSet<>(Arrays.asList(tokens));

        String bestMatch = "General Illness (consult doctor)";
        double bestScore = 0.0;

        for (Rule rule : RULES) {
            long matches = rule.keywords().stream()
                .filter(k -> symptomSet.stream().anyMatch(s -> s.contains(k) || k.contains(s)))
                .count();
            if (matches == 0) continue;

            double score = ((double) matches / rule.keywords().size()) * rule.confidence();
            if (score > bestScore) {
                bestScore = score;
                bestMatch = rule.disease() + " (confidence: " + String.format("%.0f", score * 100) + "%)";
            }
        }
        return bestMatch;
    }

    private record Rule(List<String> keywords, String disease, double confidence) {}
}