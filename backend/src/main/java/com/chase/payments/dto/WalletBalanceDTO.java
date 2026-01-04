package com.chase.payments.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Wallet Balance DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletBalanceDTO {
    private BigDecimal balance;
    private String currency;
}

