package com.chase.payments.controller;

import com.chase.payments.dto.PaymentRequestDTO;
import com.chase.payments.dto.PaymentResponseDTO;
import com.chase.payments.dto.PaymentVerificationDTO;
import com.chase.payments.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Payment Controller
 */
@RestController
@RequestMapping("/payments")
@CrossOrigin(origins = "*")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @PostMapping("/create")
    public ResponseEntity<PaymentResponseDTO> createPayment(@Valid @RequestBody PaymentRequestDTO requestDTO,
                                                           HttpServletRequest httpRequest) {
        PaymentResponseDTO response = paymentService.createPaymentRequest(requestDTO, httpRequest);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{referenceId}")
    public ResponseEntity<PaymentResponseDTO> getPayment(@PathVariable String referenceId) {
        PaymentResponseDTO response = paymentService.getPaymentByReferenceId(referenceId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/my-payments")
    public ResponseEntity<List<PaymentResponseDTO>> getMyPayments() {
        List<PaymentResponseDTO> payments = paymentService.getUserPayments();
        return ResponseEntity.ok(payments);
    }
    
    @PostMapping("/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentResponseDTO> verifyPayment(@Valid @RequestBody PaymentVerificationDTO verificationDTO,
                                                             HttpServletRequest httpRequest) {
        PaymentResponseDTO response = paymentService.verifyPayment(verificationDTO.getReferenceId(), httpRequest);
        return ResponseEntity.ok(response);
    }
}

