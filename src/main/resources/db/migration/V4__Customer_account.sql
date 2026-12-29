CREATE TABLE customer_account (
                                  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  phone         VARCHAR(15)  NOT NULL,
                                  password_hash VARCHAR(100) NOT NULL,
                                  customer_id   BIGINT       NOT NULL,
                                  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  CONSTRAINT uq_account_phone    UNIQUE (phone),
                                  CONSTRAINT uq_account_customer UNIQUE (customer_id)
);