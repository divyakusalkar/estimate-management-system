-- Create Database
CREATE DATABASE IF NOT EXISTS estimate_management_db;
USE estimate_management_db;

-- Create estimates table
CREATE TABLE estimates (
    estimate_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chain_id VARCHAR(50) NOT NULL,
    group_name VARCHAR(100) NOT NULL,
    brand_name VARCHAR(100) NOT NULL,
    zone_name VARCHAR(100) NOT NULL,
    delivery_date DATETIME NOT NULL,
    delivery_details LONGTEXT,
    total_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_chain_id (chain_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create estimate_services table
CREATE TABLE estimate_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    estimate_id BIGINT NOT NULL,
    service_name VARCHAR(100) NOT NULL,
    qty INT NOT NULL,
    cost_per_unit DECIMAL(12, 2) NOT NULL,
    total_cost DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (estimate_id) REFERENCES estimates(estimate_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for better query performance
CREATE INDEX idx_estimate_id ON estimate_services(estimate_id);
