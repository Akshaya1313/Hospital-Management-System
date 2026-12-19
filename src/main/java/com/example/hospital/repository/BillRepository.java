package com.example.hospital.repository;

import com.example.hospital.entity.Bill;
import com.example.hospital.entity.Bill.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByPatientId(Long patientId);
    List<Bill> findByPaymentStatus(PaymentStatus status);
    List<Bill> findByAppointmentId(Long appointmentId);
}