package com.chase.payments.controller;

import com.chase.payments.service.CSVReconciliationService;
import com.chase.payments.service.CSVReconciliationService.ReconciliationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Admin Controller
 */
@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private CSVReconciliationService csvReconciliationService;
    
    @PostMapping("/upload-bank-statement")
    public ResponseEntity<ReconciliationResult> uploadBankStatement(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest httpRequest) {
        try {
            ReconciliationResult result = csvReconciliationService.processCSV(file, httpRequest);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

