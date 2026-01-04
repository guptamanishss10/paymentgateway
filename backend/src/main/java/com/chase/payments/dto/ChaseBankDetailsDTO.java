package com.chase.payments.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Chase Bank Details DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChaseBankDetailsDTO {
    private String bankName;
    private String accountName;
    private String accountNumber;
    private String routingNumber;
    private String accountType;
    private String instructions;
}

