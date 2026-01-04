package com.chase.payments.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Reference ID Generator
 * Generates unique reference IDs for payment requests
 */
public class ReferenceIdGenerator {
    
    private static final String PREFIX = "CHASE";
    private static final Random random = new Random();
    
    /**
     * Generate a unique reference ID
     * Format: CHASE-YYYYMMDD-HHMMSS-XXXXX
     */
    public static String generate() {
        LocalDateTime now = LocalDateTime.now();
        String dateTime = now.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String randomSuffix = String.format("%05d", random.nextInt(100000));
        return PREFIX + "-" + dateTime + "-" + randomSuffix;
    }
}

