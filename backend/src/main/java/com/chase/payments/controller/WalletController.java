package com.chase.payments.controller;

import com.chase.payments.dto.WalletBalanceDTO;
import com.chase.payments.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Wallet Controller
 */
@RestController
@RequestMapping("/wallet")
@CrossOrigin(origins = "*")
public class WalletController {
    
    @Autowired
    private WalletService walletService;
    
    @GetMapping("/balance")
    public ResponseEntity<WalletBalanceDTO> getBalance() {
        WalletBalanceDTO balance = walletService.getWalletBalance();
        return ResponseEntity.ok(balance);
    }
}

