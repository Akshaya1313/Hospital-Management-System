package com.example.hospital.controller;

import com.example.hospital.ai.DiseasePredictionService;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.DiagnosisNote;
import com.example.hospital.entity.Patient;
import com.example.hospital.service.AppointmentService;
import com.example.hospital.service.DiagnosisService;
import com.example.hospital.service.DoctorService;
import com.example.hospital.service.PatientService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/doctor")
@PreAuthorize("hasRole('DOCTOR')")
public class DoctorController {

    private final AppointmentService appointmentService;
    private final DiagnosisService diagnosisService;
    private final DiseasePredictionService diseasePredictionService;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public DoctorController(AppointmentService appointmentService,
                            DiagnosisService diagnosisService,
                            DiseasePredictionService diseasePredictionService,
                            DoctorService doctorService,
                            PatientService patientService) {
        this.appointmentService = appointmentService;
        this.diagnosisService = diagnosisService;
        this.diseasePredictionService = diseasePredictionService;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        model.addAttribute("todayAppointments", appointmentService.getTodaysAppointments());
        return "doctor/doctordashboard";
    }

    @GetMapping("/patients")
    public String viewPatients(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "doctor/patients";
    }

    // ── Update appointment status ──────────────────────────────────────────
    @PostMapping("/appointments/update-status/{id}")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam Appointment.Status status,
                               RedirectAttributes ra) {
        appointmentService.updateStatus(id, status);
        ra.addFlashAttribute("success", "Appointment status updated!");
        return "redirect:/doctor/patients";
    }

    // ── Diagnosis form ─────────────────────────────────────────────────────
    @GetMapping("/diagnosis/{appointmentId}")
    public String diagnosisForm(@PathVariable Long appointmentId, Model model) {
        Appointment appointment = appointmentService.getAppointmentById(appointmentId);
        model.addAttribute("appointment", appointment);
        try {
            model.addAttribute("note", diagnosisService.getDiagnosisByAppointment(appointmentId));
        } catch (Exception e) {
            model.addAttribute("note", null);
        }
        return "doctor/diagnosis";
    }

    @PostMapping("/diagnosis/save")
    public String saveDiagnosis(@RequestParam Long appointmentId,
                                @RequestParam String symptoms,
                                @RequestParam String diagnosis,
                                @RequestParam String prescription,
                                RedirectAttributes ra) {
        DiagnosisNote note = diagnosisService.saveDiagnosis(
                appointmentId, symptoms, diagnosis, prescription);
        ra.addFlashAttribute("success",
                "Diagnosis saved! Predicted: " + note.getPredictedDisease());
        return "redirect:/doctor/dashboard";
    }

    // ── Patient history ────────────────────────────────────────────────────
    @GetMapping("/patient-history/{patientId}")
    public String patientHistory(@PathVariable Long patientId, Model model) {
        Patient patient = patientService.getPatientById(patientId);
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patientId);

        // Build a map of appointmentId -> DiagnosisNote for easy lookup in template
        Map<Long, DiagnosisNote> diagnosisMap = new HashMap<>();
        for (Appointment apt : appointments) {
            try {
                DiagnosisNote note = diagnosisService.getDiagnosisByAppointment(apt.getId());
                if (note != null) diagnosisMap.put(apt.getId(), note);
            } catch (Exception ignored) {}
        }

        model.addAttribute("patient", patient);
        model.addAttribute("appointments", appointments);
        model.addAttribute("diagnosisMap", diagnosisMap);
        return "doctor/patient-history";
    }

    // ── AI prediction ──────────────────────────────────────────────────────
    @PostMapping("/ai/predict")
    @ResponseBody
    public String predictDisease(@RequestParam String symptoms) {
        return diseasePredictionService.predict(symptoms);
    }
}