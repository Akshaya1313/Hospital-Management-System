package com.example.hospital.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bills")
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @Column(precision = 10, scale = 2)
    private BigDecimal consultationFee = BigDecimal.valueOf(500);

    @Column(precision = 10, scale = 2)
    private BigDecimal medicineCost = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal testCost = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    public enum PaymentStatus { PAID, UNPAID, PARTIAL }

    public Bill() {}

    @PrePersist
    @PreUpdate
    public void calculateTotal() {
        this.totalAmount = consultationFee
            .add(medicineCost != null ? medicineCost : BigDecimal.ZERO)
            .add(testCost != null ? testCost : BigDecimal.ZERO);
    }

    // Manual Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Bill b = new Bill();
        public Builder patient(Patient p)           { b.patient = p; return this; }
        public Builder appointment(Appointment a)   { b.appointment = a; return this; }
        public Builder consultationFee(BigDecimal f){ b.consultationFee = f; return this; }
        public Builder medicineCost(BigDecimal m)   { b.medicineCost = m; return this; }
        public Builder testCost(BigDecimal t)       { b.testCost = t; return this; }
        public Builder paymentStatus(PaymentStatus s){ b.paymentStatus = s; return this; }
        public Bill build()                         { return b; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }
    public BigDecimal getMedicineCost() { return medicineCost; }
    public void setMedicineCost(BigDecimal medicineCost) { this.medicineCost = medicineCost; }
    public BigDecimal getTestCost() { return testCost; }
    public void setTestCost(BigDecimal testCost) { this.testCost = testCost; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
}