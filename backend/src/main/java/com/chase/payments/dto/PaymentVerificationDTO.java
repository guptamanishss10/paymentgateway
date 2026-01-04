package com.chase.payments.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payment Verification DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerificationDTO {
    
    @NotBlank(message = "Reference ID is required")
    private String referenceId;
    
    private String notes;
}

