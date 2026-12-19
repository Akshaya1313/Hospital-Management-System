package com.example.hospital.controller;

import com.example.hospital.entity.*;
import com.example.hospital.service.*;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final DoctorService doctorService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final UserService userService;
private final BillService billService;
    public AdminController(DoctorService doctorService,
                           PatientService patientService,
                           AppointmentService appointmentService,
                           UserService userService,
                           BillService billService) {
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.userService = userService;
        this.billService = billService;
    }
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
    model.addAttribute("totalDoctors", doctorService.getAllDoctors().size());
    model.addAttribute("totalPatients", patientService.getAllPatients().size());
    model.addAttribute("totalAppointments", appointmentService.getAllAppointments().size());
    model.addAttribute("todayAppointments", appointmentService.getTodaysAppointments());
    return "admin/dashboard";
}

    @GetMapping("/doctors")
    public String listDoctors(Model model) {
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("doctor", new Doctor());
        return "admin/doctors";
    }

    @PostMapping("/doctors/add")
    public String addDoctor(@Valid @ModelAttribute Doctor doctor,
                            BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/doctors";
        }
        doctorService.addDoctor(doctor);
        ra.addFlashAttribute("success", "Doctor added successfully!");
        return "redirect:/admin/doctors";
    }

    @PostMapping("/doctors/delete/{id}")
    public String deleteDoctor(@PathVariable Long id, RedirectAttributes ra) {
        doctorService.deleteDoctor(id);
        ra.addFlashAttribute("success", "Doctor deleted successfully!");
        return "redirect:/admin/doctors";
    }

    @GetMapping("/patients")
    public String listPatients(Model model) {
        model.addAttribute("patients", patientService.getAllPatients());
        return "admin/patients";
    }

    @GetMapping("/appointments")
    public String listAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "admin/appointments";
    }

    @PostMapping("/appointments/update-status/{id}")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam Appointment.Status status,
                               RedirectAttributes ra) {
        appointmentService.updateStatus(id, status);
        ra.addFlashAttribute("success", "Appointment status updated!");
        return "redirect:/admin/appointments";
    }
    @GetMapping("/bills")
public String viewBills(Model model) {
    List<Bill> bills = billService.getAllBills();
    BigDecimal totalRevenue = bills.stream()
        .filter(b -> b.getPaymentStatus() == Bill.PaymentStatus.PAID)
        .map(Bill::getTotalAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal pendingRevenue = bills.stream()
        .filter(b -> b.getPaymentStatus() == Bill.PaymentStatus.UNPAID)
        .map(Bill::getTotalAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    model.addAttribute("bills", bills);
    model.addAttribute("totalRevenue", totalRevenue);
    model.addAttribute("pendingRevenue", pendingRevenue);
    return "admin/bills";
}
}