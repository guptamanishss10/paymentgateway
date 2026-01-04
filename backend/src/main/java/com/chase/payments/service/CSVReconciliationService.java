package com.chase.payments.service;

import com.chase.payments.entity.BankTransaction;
import com.chase.payments.entity.PaymentRequest;
import com.chase.payments.entity.User;
import com.chase.payments.repository.BankTransactionRepository;
import com.chase.payments.repository.PaymentRequestRepository;
import com.chase.payments.repository.WalletRepository;
import com.chase.payments.entity.Wallet;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * CSV Reconciliation Service
 * Parses Chase bank statement CSV and matches transactions with payment requests
 */
@Service
public class CSVReconciliationService {
    
    @Autowired
    private BankTransactionRepository bankTransactionRepository;
    
    @Autowired
    private PaymentRequestRepository paymentRequestRepository;
    
    @Autowired
    private WalletRepository walletRepository;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private AuditService auditService;
    
    // Pattern to extract reference ID from description (CHASE-YYYYMMDD-HHMMSS-XXXXX)
    private static final Pattern REFERENCE_PATTERN = Pattern.compile("CHASE-[0-9]{8}-[0-9]{6}-[0-9]{5}");
    
    @Transactional
    public ReconciliationResult processCSV(MultipartFile file, HttpServletRequest httpRequest) throws IOException, CsvException {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Only admins can upload bank statements");
        }
        
        List<BankTransaction> transactions = parseCSV(file);
        List<MatchedTransaction> matched = new ArrayList<>();
        List<BankTransaction> unmatched = new ArrayList<>();
        
        for (BankTransaction transaction : transactions) {
            // Extract reference ID from description
            String referenceId = extractReferenceId(transaction.getDescription());
            
            if (referenceId != null) {
                // Try to match with payment request
                PaymentRequest paymentRequest = paymentRequestRepository.findByReferenceId(referenceId)
                        .orElse(null);
                
                if (paymentRequest != null && 
                    paymentRequest.getStatus() == PaymentRequest.PaymentStatus.PENDING &&
                    paymentRequest.getAmount().compareTo(transaction.getAmount()) == 0) {
                    
                    // Match found
                    transaction.setPaymentRequest(paymentRequest);
                    transaction.setReferenceId(referenceId);
                    transaction.setStatus(BankTransaction.TransactionStatus.MATCHED);
                    transaction.setMatchedBy(admin);
                    transaction.setMatchedAt(java.time.LocalDateTime.now());
                    
                    // Update payment request
                    paymentRequest.setStatus(PaymentRequest.PaymentStatus.SUCCESS);
                    paymentRequest.setVerifiedAt(java.time.LocalDateTime.now());
                    paymentRequest.setVerifiedBy(admin);
                    paymentRequestRepository.save(paymentRequest);
                    
                    // Credit wallet
                    Wallet wallet = walletRepository.findByUser(paymentRequest.getUser())
                            .orElseThrow(() -> new RuntimeException("Wallet not found"));
                    wallet.setBalance(wallet.getBalance().add(transaction.getAmount()));
                    walletRepository.save(wallet);
                    
                    matched.add(new MatchedTransaction(transaction, paymentRequest));
                } else {
                    transaction.setStatus(BankTransaction.TransactionStatus.UNMATCHED);
                    unmatched.add(transaction);
                }
            } else {
                transaction.setStatus(BankTransaction.TransactionStatus.UNMATCHED);
                unmatched.add(transaction);
            }
            
            transaction.setSource("CSV_UPLOAD");
            bankTransactionRepository.save(transaction);
        }
        
        // Log action
        auditService.logAction(admin, "CSV_UPLOADED", "BANK_TRANSACTION", null,
                String.format("CSV uploaded: %d transactions, %d matched, %d unmatched", 
                        transactions.size(), matched.size(), unmatched.size()), httpRequest);
        
        return new ReconciliationResult(transactions.size(), matched.size(), unmatched.size(), matched, unmatched);
    }
    
    private List<BankTransaction> parseCSV(MultipartFile file) throws IOException, CsvException {
        List<BankTransaction> transactions = new ArrayList<>();
        
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            List<String[]> records = reader.readAll();
            
            // Skip header row if present
            int startIndex = 0;
            if (records.size() > 0 && isHeaderRow(records.get(0))) {
                startIndex = 1;
            }
            
            // Expected CSV format: Date, Amount, Description, Reference
            // Adjust parsing based on actual Chase CSV format
            for (int i = startIndex; i < records.size(); i++) {
                String[] record = records.get(i);
                if (record.length < 3) continue;
                
                try {
                    BankTransaction transaction = new BankTransaction();
                    
                    // Parse date (adjust format as needed)
                    String dateStr = record[0].trim();
                    transaction.setTransactionDate(parseDate(dateStr));
                    
                    // Parse amount (remove $ and commas)
                    String amountStr = record[1].trim().replace("$", "").replace(",", "");
                    transaction.setAmount(new BigDecimal(amountStr));
                    
                    // Description
                    transaction.setDescription(record.length > 2 ? record[2].trim() : "");
                    
                    // Bank reference (if available)
                    if (record.length > 3) {
                        transaction.setBankReference(record[3].trim());
                    }
                    
                    transaction.setCurrency("USD");
                    transactions.add(transaction);
                } catch (Exception e) {
                    // Skip invalid rows
                    System.err.println("Error parsing row " + i + ": " + e.getMessage());
                }
            }
        }
        
        return transactions;
    }
    
    private boolean isHeaderRow(String[] row) {
        if (row.length == 0) return false;
        String first = row[0].toLowerCase();
        return first.contains("date") || first.contains("transaction");
    }
    
    private LocalDate parseDate(String dateStr) {
        // Try common date formats
        String[] formats = {
            "MM/dd/yyyy", "yyyy-MM-dd", "dd-MM-yyyy", 
            "MM-dd-yyyy", "yyyy/MM/dd"
        };
        
        for (String format : formats) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format));
            } catch (Exception e) {
                // Try next format
            }
        }
        
        throw new IllegalArgumentException("Unable to parse date: " + dateStr);
    }
    
    private String extractReferenceId(String description) {
        if (description == null || description.isEmpty()) {
            return null;
        }
        
        java.util.regex.Matcher matcher = REFERENCE_PATTERN.matcher(description);
        if (matcher.find()) {
            return matcher.group();
        }
        
        return null;
    }
    
    // Inner classes for result
    public static class ReconciliationResult {
        private int totalTransactions;
        private int matchedCount;
        private int unmatchedCount;
        private List<MatchedTransaction> matched;
        private List<BankTransaction> unmatched;
        
        public ReconciliationResult(int totalTransactions, int matchedCount, int unmatchedCount,
                                   List<MatchedTransaction> matched, List<BankTransaction> unmatched) {
            this.totalTransactions = totalTransactions;
            this.matchedCount = matchedCount;
            this.unmatchedCount = unmatchedCount;
            this.matched = matched;
            this.unmatched = unmatched;
        }
        
        // Getters
        public int getTotalTransactions() { return totalTransactions; }
        public int getMatchedCount() { return matchedCount; }
        public int getUnmatchedCount() { return unmatchedCount; }
        public List<MatchedTransaction> getMatched() { return matched; }
        public List<BankTransaction> getUnmatched() { return unmatched; }
    }
    
    public static class MatchedTransaction {
        private BankTransaction transaction;
        private PaymentRequest paymentRequest;
        
        public MatchedTransaction(BankTransaction transaction, PaymentRequest paymentRequest) {
            this.transaction = transaction;
            this.paymentRequest = paymentRequest;
        }
        
        // Getters
        public BankTransaction getTransaction() { return transaction; }
        public PaymentRequest getPaymentRequest() { return paymentRequest; }
    }
}

