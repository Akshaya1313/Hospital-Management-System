package com.example.hospital.service;

import com.example.hospital.entity.Bill;
import com.example.hospital.entity.Bill.PaymentStatus;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.Appointment;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.repository.BillRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class BillService {

    private final BillRepository billRepository;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public BillService(BillRepository billRepository,
                       PatientService patientService,
                       AppointmentService appointmentService) {
        this.billRepository = billRepository;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    public Bill generateBill(Long patientId, Long appointmentId,
                             BigDecimal medicineCost, BigDecimal testCost) {
        Patient patient = patientService.getPatientById(patientId);
        Appointment appointment = appointmentService.getAppointmentById(appointmentId);

        Bill bill = Bill.builder()
            .patient(patient)
            .appointment(appointment)
            .consultationFee(BigDecimal.valueOf(500))
            .medicineCost(medicineCost != null ? medicineCost : BigDecimal.ZERO)
            .testCost(testCost != null ? testCost : BigDecimal.ZERO)
            .paymentStatus(PaymentStatus.UNPAID)
            .build();
        bill.calculateTotal();

        return billRepository.save(bill);
    }

    public Bill updatePaymentStatus(Long billId, PaymentStatus status) {
        Bill bill = getBillById(billId);
        bill.setPaymentStatus(status);
        return billRepository.save(bill);
    }

    public Bill getBillById(Long id) {
    return billRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Bill not found"));
}

    public List<Bill> getBillsByPatient(Long patientId) {
        return billRepository.findByPatientId(patientId);
    }

    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }
}