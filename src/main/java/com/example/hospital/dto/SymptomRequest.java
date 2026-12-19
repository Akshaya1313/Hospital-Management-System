package com.example.hospital.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SymptomRequest {

    @NotBlank(message = "Symptoms input cannot be empty")
    private String symptomsRaw;        // raw comma-separated input from the form
                                       // e.g. "fever, cough, headache"

    private List<String> symptomList;  // parsed list (populated in service layer)

    private Long patientId;            // optional: link prediction to a patient
    private Long appointmentId;        // optional: link prediction to an appointment

    // Utility: split raw input into a clean list
    public List<String> parseSymptoms() {
        if (symptomsRaw == null || symptomsRaw.isBlank()) {
            return List.of();
        }
        this.symptomList = List.of(symptomsRaw
            .toLowerCase()
            .split("[,\\s]+"))
            .stream()
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toList();
        return this.symptomList;
    }
}
