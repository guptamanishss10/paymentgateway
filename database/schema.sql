-- ============================================
-- Chase for Business ACH Payment System
-- Database Schema (MySQL)
-- ============================================

CREATE DATABASE IF NOT EXISTS chase_payment_system;
USE chase_payment_system;

-- ============================================
-- Users Table
-- ============================================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Wallet Table
-- ============================================
CREATE TABLE wallet (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    balance DECIMAL(15, 2) DEFAULT 0.00,
    currency VARCHAR(3) DEFAULT 'USD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_wallet (user_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Payment Request Table
-- ============================================
CREATE TABLE payment_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    reference_id VARCHAR(50) UNIQUE NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    status ENUM('PENDING', 'SUCCESS', 'FAILED', 'CANCELLED') DEFAULT 'PENDING',
    description TEXT,
    chase_account_name VARCHAR(255) NOT NULL,
    chase_account_number VARCHAR(50) NOT NULL,
    chase_routing_number VARCHAR(50) NOT NULL,
    instructions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    verified_at TIMESTAMP NULL,
    verified_by BIGINT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_reference_id (reference_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Bank Transactions Table
-- ============================================
CREATE TABLE bank_transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_request_id BIGINT NULL,
    reference_id VARCHAR(50) NULL,
    transaction_date DATE NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    description TEXT,
    bank_reference VARCHAR(255),
    status ENUM('PENDING', 'MATCHED', 'UNMATCHED', 'PROCESSED') DEFAULT 'PENDING',
    matched_at TIMESTAMP NULL,
    matched_by BIGINT NULL,
    source VARCHAR(50) DEFAULT 'MANUAL', -- MANUAL, CSV_UPLOAD
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (payment_request_id) REFERENCES payment_request(id) ON DELETE SET NULL,
    FOREIGN KEY (matched_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_reference_id (reference_id),
    INDEX idx_payment_request_id (payment_request_id),
    INDEX idx_status (status),
    INDEX idx_transaction_date (transaction_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Audit Logs Table
-- ============================================
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NULL,
    action_type VARCHAR(100) NOT NULL, -- LOGIN, PAYMENT_CREATED, PAYMENT_VERIFIED, CSV_UPLOADED, etc.
    entity_type VARCHAR(50), -- PAYMENT_REQUEST, BANK_TRANSACTION, WALLET, etc.
    entity_id BIGINT NULL,
    description TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_action_type (action_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Sample Data (for testing)
-- ============================================

-- Default admin user (password: admin123 - should be changed in production)
-- Password hash for 'admin123' using BCrypt (rounds=10)
INSERT INTO users (username, email, password_hash, full_name, role) VALUES
('admin', 'admin@chasepayments.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Administrator', 'ADMIN');

-- Default test user (password: user123 - should be changed in production)
INSERT INTO users (username, email, password_hash, full_name, role) VALUES
('testuser', 'user@example.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HFj9h4Uo9b3xJ5K8Y5z2O', 'Test User', 'USER');

-- Create wallets for users
INSERT INTO wallet (user_id, balance) VALUES
(1, 0.00),
(2, 0.00);

