package com.example.hospital.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.hospital.entity.DiagnosisNote;

import java.util.List;
import java.util.Optional;

public interface DiagnosisNoteRepository extends JpaRepository<DiagnosisNote, Long> {
    List<DiagnosisNote> findByDoctorId(Long doctorId);
    List<DiagnosisNote> findByPatientId(Long patientId);
    Optional<DiagnosisNote> findByAppointmentId(Long appointmentId);
}