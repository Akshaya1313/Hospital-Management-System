package com.example.hospital.controller;

import com.example.hospital.entity.*;
import com.example.hospital.service.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/receptionist")
@PreAuthorize("hasRole('RECEPTIONIST')")
public class ReceptionistController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final BillService billService;

    public ReceptionistController(PatientService patientService,
                                  DoctorService doctorService,
                                  AppointmentService appointmentService,
                                  BillService billService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.billService = billService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("todayAppointments", appointmentService.getTodaysAppointments());
        model.addAttribute("totalPatients", patientService.getAllPatients().size());
        return "receptionist/dashboard";
    }

    @GetMapping("/register-patient")
    public String registerPatientForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "receptionist/register-patient";
    }

    @PostMapping("/register-patient")
    public String registerPatient(@Valid @ModelAttribute Patient patient,
                                  BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/receptionist/register-patient";
        }
        patientService.registerPatient(patient);
        ra.addFlashAttribute("success", "Patient registered successfully!");
        return "redirect:/receptionist/dashboard";
    }

    @GetMapping("/search-patients")
    public String searchPatients(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String contact,
                                 Model model) {
        List<Patient> patients = null;
        if (name != null && !name.trim().isEmpty()) {
            patients = patientService.searchPatients(name.trim());
            model.addAttribute("searchName", name);
        } else if (contact != null && !contact.trim().isEmpty()) {
            patients = patientService.searchByContact(contact.trim());
            model.addAttribute("searchContact", contact);
        }
        model.addAttribute("patients", patients);
        return "receptionist/search-patients";
    }

    @GetMapping("/book-appointment")
    public String bookAppointmentForm(@RequestParam(required = false) Long patientId, Model model) {
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAvailableDoctors());
        model.addAttribute("selectedPatientId", patientId);
        return "receptionist/book-appointment";
    }

    @PostMapping("/book-appointment")
    public String bookAppointment(@RequestParam Long patientId,
                                  @RequestParam Long doctorId,
                                  @RequestParam String appointmentDate,
                                  @RequestParam(required = false) String notes,
                                  RedirectAttributes ra) {
        Patient patient = patientService.getPatientById(patientId);
        Doctor doctor = doctorService.getDoctorById(doctorId);
        Appointment appointment = Appointment.builder()
            .patient(patient)
            .doctor(doctor)
            .appointmentDate(java.time.LocalDate.parse(appointmentDate))
            .notes(notes)
            .build();
        appointmentService.bookAppointment(appointment);
        ra.addFlashAttribute("success", "Appointment booked successfully!");
        return "redirect:/receptionist/appointments";
    }

    @GetMapping("/appointments")
    public String viewAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "receptionist/appointments";
    }

    @GetMapping("/bill/generate/{appointmentId}")
    public String billForm(@PathVariable Long appointmentId, Model model) {
        model.addAttribute("appointment", appointmentService.getAppointmentById(appointmentId));
        return "receptionist/generate-bill";
    }

    @PostMapping("/bill/generate")
    public String generateBill(@RequestParam Long patientId,
                               @RequestParam Long appointmentId,
                               @RequestParam(defaultValue = "0") BigDecimal medicineCost,
                               @RequestParam(defaultValue = "0") BigDecimal testCost,
                               RedirectAttributes ra) {
        Bill bill = billService.generateBill(patientId, appointmentId, medicineCost, testCost);
        ra.addFlashAttribute("success", "Bill generated! Total: Rs." + bill.getTotalAmount());
        return "redirect:/receptionist/bills";
    }

    @GetMapping("/bills")
    public String viewBills(Model model) {
        model.addAttribute("bills", billService.getAllBills());
        return "receptionist/bills";
    }

    @PostMapping("/bill/pay/{id}")
    public String markPaid(@PathVariable Long id, RedirectAttributes ra) {
        billService.updatePaymentStatus(id, Bill.PaymentStatus.PAID);
        ra.addFlashAttribute("success", "Bill marked as paid!");
        return "redirect:/receptionist/bills";
    }

    // ── PDF Bill Print ─────────────────────────────────────────────────────
    @GetMapping("/bill/print/{id}")
    public void printBill(@PathVariable Long id, HttpServletResponse response)
            throws IOException, DocumentException {

        Bill bill = billService.getBillById(id);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=bill_" + id + ".pdf");

        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // Fonts
        Font titleFont  = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD,   new BaseColor(26, 35, 126));
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD,   BaseColor.WHITE);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY);
        Font boldFont   = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD,   BaseColor.BLACK);
        Font totalFont  = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD,   new BaseColor(26, 35, 126));
        Font smallFont  = new Font(Font.FontFamily.HELVETICA,  9, Font.NORMAL, BaseColor.GRAY);

        // ── Header ──────────────────────────────────────────────────────────
        Paragraph hospital = new Paragraph("🏥 Smart Hospital Management System", titleFont);
        hospital.setAlignment(Element.ALIGN_CENTER);
        document.add(hospital);

        Paragraph subtitle = new Paragraph("Patient Bill / Receipt",
                new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.GRAY));
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(4);
        document.add(subtitle);

        LineSeparator line = new LineSeparator();
        line.setLineColor(new BaseColor(26, 35, 126));
        document.add(new Chunk(line));
        document.add(Chunk.NEWLINE);

        // ── Bill Info Table ─────────────────────────────────────────────────
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(15);

        addInfoCell(infoTable, "Bill ID:",        "#" + bill.getId(),                                          boldFont, normalFont);
        addInfoCell(infoTable, "Date:",           LocalDate.now().toString(),                                  boldFont, normalFont);
        addInfoCell(infoTable, "Patient Name:",   bill.getPatient().getName(),                                 boldFont, normalFont);
        addInfoCell(infoTable, "Doctor:",         bill.getAppointment() != null
                                                     ? bill.getAppointment().getDoctor().getName() : "N/A",   boldFont, normalFont);
        addInfoCell(infoTable, "Contact:",        bill.getPatient().getContact() != null
                                                     ? bill.getPatient().getContact() : "N/A",                boldFont, normalFont);
        addInfoCell(infoTable, "Payment Status:", bill.getPaymentStatus().name(),                              boldFont, normalFont);
        document.add(infoTable);

        // ── Charges Table ───────────────────────────────────────────────────
        Paragraph chargesTitle = new Paragraph("Charges Breakdown", boldFont);
        chargesTitle.setSpacingAfter(6);
        document.add(chargesTitle);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 2f});
        table.setSpacingAfter(15);

        addTableHeader(table, "Description", headerFont);
        addTableHeader(table, "Amount",      headerFont);

        addTableRow(table, "Consultation Fee", "Rs. " + bill.getConsultationFee(), normalFont, boldFont);
        addTableRow(table, "Medicine Cost",    "Rs. " + bill.getMedicineCost(),    normalFont, boldFont);
        addTableRow(table, "Test / Lab Cost",  "Rs. " + bill.getTestCost(),        normalFont, boldFont);

        // Total row
        PdfPCell totalLabelCell = new PdfPCell(new Phrase("TOTAL AMOUNT", totalFont));
        totalLabelCell.setBorderColor(new BaseColor(26, 35, 126));
        totalLabelCell.setPadding(10);
        totalLabelCell.setBackgroundColor(new BaseColor(232, 240, 254));
        table.addCell(totalLabelCell);

        PdfPCell totalValueCell = new PdfPCell(new Phrase("Rs. " + bill.getTotalAmount(), totalFont));
        totalValueCell.setBorderColor(new BaseColor(26, 35, 126));
        totalValueCell.setPadding(10);
        totalValueCell.setBackgroundColor(new BaseColor(232, 240, 254));
        totalValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(totalValueCell);

        document.add(table);

        // ── Footer ──────────────────────────────────────────────────────────
        document.add(new Chunk(line));
        document.add(Chunk.NEWLINE);

        Paragraph footer = new Paragraph("Thank you for choosing Smart Hospital. Get well soon! 💙", smallFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        Paragraph generated = new Paragraph("Generated on: " + LocalDate.now(), smallFont);
        generated.setAlignment(Element.ALIGN_CENTER);
        document.add(generated);

        document.close();
    }

    // ── PDF Helper Methods ──────────────────────────────────────────────────
    private void addInfoCell(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(4);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(4);
        table.addCell(valueCell);
    }

    private void addTableHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new BaseColor(26, 35, 126));
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addTableRow(PdfPTable table, String description, String amount, Font descFont, Font amtFont) {
        PdfPCell descCell = new PdfPCell(new Phrase(description, descFont));
        descCell.setPadding(8);
        descCell.setBorderColor(BaseColor.LIGHT_GRAY);
        table.addCell(descCell);

        PdfPCell amtCell = new PdfPCell(new Phrase(amount, amtFont));
        amtCell.setPadding(8);
        amtCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        amtCell.setBorderColor(BaseColor.LIGHT_GRAY);
        table.addCell(amtCell);
    }
}