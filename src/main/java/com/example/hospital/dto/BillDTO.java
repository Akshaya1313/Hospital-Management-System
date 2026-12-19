package com.example.hospital.dto;

import com.example.hospital.entity.Bill.PaymentStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillDTO {

    private Long id;

    @NotNull(message = "Patient is required")
    private Long patientId;

    private String patientName;       // for display purposes

    private Long appointmentId;
    private String appointmentDate;   // formatted string for display

    @DecimalMin(value = "0.0", message = "Consultation fee cannot be negative")
    private BigDecimal consultationFee = BigDecimal.valueOf(500);

    @DecimalMin(value = "0.0", message = "Medicine cost cannot be negative")
    private BigDecimal medicineCost = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Test cost cannot be negative")
    private BigDecimal testCost = BigDecimal.ZERO;

    private BigDecimal totalAmount;   // auto-calculated

    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    private String generatedAt;       // formatted string for display

    // Helper: calculate total from parts
    public BigDecimal calculateTotal() {
        BigDecimal consultation = consultationFee != null ? consultationFee : BigDecimal.valueOf(500);
        BigDecimal medicine    = medicineCost    != null ? medicineCost    : BigDecimal.ZERO;
        BigDecimal test        = testCost        != null ? testCost        : BigDecimal.ZERO;
        this.totalAmount = consultation.add(medicine).add(test);
        return this.totalAmount;
    }
}