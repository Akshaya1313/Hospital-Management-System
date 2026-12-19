package com.example.hospital.dto;

import com.example.hospital.entity.Appointment.Status;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDTO {

    private Long id;

    @NotNull(message = "Doctor is required")
    private Long doctorId;

    private String doctorName;        // for display purposes
    private String doctorSpecialization;

    @NotNull(message = "Patient is required")
    private Long patientId;

    private String patientName;       // for display purposes
    private int patientAge;
    private String patientContact;

    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date cannot be in the past")
    private LocalDate appointmentDate;

    private LocalTime appointmentTime;

    private Status status = Status.PENDING;

    private String notes;
}