package com.chase.payments.service;

import com.chase.payments.dto.WalletBalanceDTO;
import com.chase.payments.entity.User;
import com.chase.payments.entity.Wallet;
import com.chase.payments.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Wallet Service
 */
@Service
public class WalletService {
    
    @Autowired
    private WalletRepository walletRepository;
    
    @Autowired
    private AuthService authService;
    
    public WalletBalanceDTO getWalletBalance() {
        User user = authService.getCurrentUser();
        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        
        return new WalletBalanceDTO(wallet.getBalance(), wallet.getCurrency());
    }
    
    public Wallet getOrCreateWallet(User user) {
        return walletRepository.findByUser(user)
                .orElseGet(() -> {
                    Wallet newWallet = new Wallet();
                    newWallet.setUser(user);
                    newWallet.setBalance(java.math.BigDecimal.ZERO);
                    newWallet.setCurrency("USD");
                    return walletRepository.save(newWallet);
                });
    }
}

