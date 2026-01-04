package com.chase.payments.service;

import com.chase.payments.dto.ChaseBankDetailsDTO;
import com.chase.payments.dto.PaymentRequestDTO;
import com.chase.payments.dto.PaymentResponseDTO;
import com.chase.payments.entity.PaymentRequest;
import com.chase.payments.entity.User;
import com.chase.payments.entity.Wallet;
import com.chase.payments.repository.PaymentRequestRepository;
import com.chase.payments.repository.WalletRepository;
import com.chase.payments.util.ReferenceIdGenerator;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Payment Service
 */
@Service
public class PaymentService {
    
    @Autowired
    private PaymentRequestRepository paymentRequestRepository;
    
    @Autowired
    private WalletRepository walletRepository;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private AuditService auditService;
    
    @Value("${chase.bank.name}")
    private String bankName;
    
    @Value("${chase.account.name}")
    private String accountName;
    
    @Value("${chase.account.number}")
    private String accountNumber;
    
    @Value("${chase.routing.number}")
    private String routingNumber;
    
    @Value("${chase.account.type}")
    private String accountType;
    
    @Value("${chase.instructions}")
    private String instructions;
    
    @Transactional
    public PaymentResponseDTO createPaymentRequest(PaymentRequestDTO requestDTO, HttpServletRequest httpRequest) {
        User user = authService.getCurrentUser();
        
        // Generate unique reference ID
        String referenceId = ReferenceIdGenerator.generate();
        
        // Create payment request
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setUser(user);
        paymentRequest.setReferenceId(referenceId);
        paymentRequest.setAmount(requestDTO.getAmount());
        paymentRequest.setCurrency("USD");
        paymentRequest.setStatus(PaymentRequest.PaymentStatus.PENDING);
        paymentRequest.setDescription(requestDTO.getDescription());
        paymentRequest.setChaseAccountName(accountName);
        paymentRequest.setChaseAccountNumber(accountNumber);
        paymentRequest.setChaseRoutingNumber(routingNumber);
        paymentRequest.setInstructions(instructions);
        
        paymentRequest = paymentRequestRepository.save(paymentRequest);
        
        // Log action
        auditService.logAction(user, "PAYMENT_CREATED", "PAYMENT_REQUEST", 
                paymentRequest.getId(), 
                "Payment request created with reference: " + referenceId, httpRequest);
        
        return convertToDTO(paymentRequest);
    }
    
    public PaymentResponseDTO getPaymentByReferenceId(String referenceId) {
        PaymentRequest paymentRequest = paymentRequestRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new RuntimeException("Payment request not found"));
        
        // Check if user owns this payment or is admin
        User currentUser = authService.getCurrentUser();
        if (!paymentRequest.getUser().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Unauthorized access");
        }
        
        return convertToDTO(paymentRequest);
    }
    
    public List<PaymentResponseDTO> getUserPayments() {
        User user = authService.getCurrentUser();
        List<PaymentRequest> payments = paymentRequestRepository.findByUserOrderByCreatedAtDesc(user);
        return payments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public PaymentResponseDTO verifyPayment(String referenceId, HttpServletRequest httpRequest) {
        PaymentRequest paymentRequest = paymentRequestRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new RuntimeException("Payment request not found"));
        
        if (paymentRequest.getStatus() == PaymentRequest.PaymentStatus.SUCCESS) {
            throw new RuntimeException("Payment already verified");
        }
        
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Only admins can verify payments");
        }
        
        // Update payment status
        paymentRequest.setStatus(PaymentRequest.PaymentStatus.SUCCESS);
        paymentRequest.setVerifiedAt(LocalDateTime.now());
        paymentRequest.setVerifiedBy(admin);
        paymentRequest = paymentRequestRepository.save(paymentRequest);
        
        // Credit wallet
        Wallet wallet = walletRepository.findByUser(paymentRequest.getUser())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        wallet.setBalance(wallet.getBalance().add(paymentRequest.getAmount()));
        walletRepository.save(wallet);
        
        // Log action
        auditService.logAction(admin, "PAYMENT_VERIFIED", "PAYMENT_REQUEST", 
                paymentRequest.getId(), 
                "Payment verified and wallet credited: " + referenceId, httpRequest);
        
        return convertToDTO(paymentRequest);
    }
    
    private PaymentResponseDTO convertToDTO(PaymentRequest paymentRequest) {
        PaymentResponseDTO dto = new PaymentResponseDTO();
        dto.setId(paymentRequest.getId());
        dto.setReferenceId(paymentRequest.getReferenceId());
        dto.setAmount(paymentRequest.getAmount());
        dto.setCurrency(paymentRequest.getCurrency());
        dto.setStatus(paymentRequest.getStatus().name());
        dto.setDescription(paymentRequest.getDescription());
        dto.setInstructions(paymentRequest.getInstructions());
        dto.setCreatedAt(paymentRequest.getCreatedAt());
        dto.setUpdatedAt(paymentRequest.getUpdatedAt());
        dto.setVerifiedAt(paymentRequest.getVerifiedAt());
        
        // Set bank details
        ChaseBankDetailsDTO bankDetails = new ChaseBankDetailsDTO();
        bankDetails.setBankName(bankName);
        bankDetails.setAccountName(paymentRequest.getChaseAccountName());
        bankDetails.setAccountNumber(paymentRequest.getChaseAccountNumber());
        bankDetails.setRoutingNumber(paymentRequest.getChaseRoutingNumber());
        bankDetails.setAccountType(accountType);
        bankDetails.setInstructions(paymentRequest.getInstructions());
        dto.setBankDetails(bankDetails);
        
        return dto;
    }
}

