package com.example.hospital.service;

import com.example.hospital.ai.DiseasePredictionService;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.DiagnosisNote;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.repository.DiagnosisNoteRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DiagnosisService {

    private final DiagnosisNoteRepository diagnosisNoteRepository;
    private final AppointmentService appointmentService;
    private final DiseasePredictionService diseasePredictionService;

    public DiagnosisService(DiagnosisNoteRepository diagnosisNoteRepository,
                            AppointmentService appointmentService,
                            DiseasePredictionService diseasePredictionService) {
        this.diagnosisNoteRepository = diagnosisNoteRepository;
        this.appointmentService = appointmentService;
        this.diseasePredictionService = diseasePredictionService;
    }

    public DiagnosisNote saveDiagnosis(Long appointmentId, String symptoms,
                                       String diagnosis, String prescription) {
        Appointment appointment = appointmentService.getAppointmentById(appointmentId);
        String predictedDisease = diseasePredictionService.predict(symptoms);

        DiagnosisNote note = diagnosisNoteRepository
            .findByAppointmentId(appointmentId)
            .orElse(DiagnosisNote.builder()
                .appointment(appointment)
                .doctor(appointment.getDoctor())
                .patient(appointment.getPatient())
                .build());

        note.setSymptoms(symptoms);
        note.setDiagnosis(diagnosis);
        note.setPrescription(prescription);
        note.setPredictedDisease(predictedDisease);

        appointmentService.updateStatus(appointmentId, Appointment.Status.COMPLETED);

        return diagnosisNoteRepository.save(note);
    }

    public List<DiagnosisNote> getDiagnosisByDoctor(Long doctorId) {
        return diagnosisNoteRepository.findByDoctorId(doctorId);
    }

    public DiagnosisNote getDiagnosisByAppointment(Long appointmentId) {
        return diagnosisNoteRepository.findByAppointmentId(appointmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Diagnosis not found"));
    }
}