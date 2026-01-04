package com.chase.payments.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment Request Entity
 */
@Entity
@Table(name = "payment_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "reference_id", unique = true, nullable = false, length = 50)
    private String referenceId;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    @Column(length = 3)
    private String currency = "USD";
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "chase_account_name", nullable = false)
    private String chaseAccountName;
    
    @Column(name = "chase_account_number", nullable = false, length = 50)
    private String chaseAccountNumber;
    
    @Column(name = "chase_routing_number", nullable = false, length = 50)
    private String chaseRoutingNumber;
    
    @Column(columnDefinition = "TEXT")
    private String instructions;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    
    @ManyToOne
    @JoinColumn(name = "verified_by")
    private User verifiedBy;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED, CANCELLED
    }
}

