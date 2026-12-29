CREATE TABLE audit_event (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             action VARCHAR(50) NOT NULL,
                             customer_id BIGINT NULL,
                             purchase_id BIGINT NULL,
                             reason VARCHAR(255) NOT NULL,
                             created_at DATETIME(6) NOT NULL,
                             INDEX idx_audit_customer (customer_id)
) ENGINE=InnoDB;