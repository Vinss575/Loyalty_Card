CREATE TABLE loyalty_card (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              customer_id BIGINT NOT NULL,
                              cycle_number INT NOT NULL,
                              status VARCHAR(20) NOT NULL,
                              stamp_count INT NOT NULL DEFAULT 0,
                              start_time DATETIME(6) NULL,
                              expiry_time DATETIME(6) NULL,
                              completion_time DATETIME(6) NULL,
                              created_at DATETIME(6) NOT NULL,
                              CONSTRAINT fk_card_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
                              CONSTRAINT uq_card_customer_cycle UNIQUE (customer_id, cycle_number)
);

CREATE TABLE purchase (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          customer_id BIGINT NOT NULL,
                          bill_reference VARCHAR(50) NOT NULL UNIQUE,
                          qualifying_quantity INT NOT NULL,
                          created_at DATETIME(6) NOT NULL,
                          CONSTRAINT fk_purchase_customer FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE TABLE stamp_entry (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             card_id BIGINT NOT NULL,
                             purchase_id BIGINT NOT NULL,
                             quantity_change INT NOT NULL,
                             reverses_entry_id BIGINT NULL,
                             correction_reason VARCHAR(255) NULL,
                             created_at DATETIME(6) NOT NULL,
                             CONSTRAINT fk_stamp_card FOREIGN KEY (card_id) REFERENCES loyalty_card(id),
                             CONSTRAINT fk_stamp_purchase FOREIGN KEY (purchase_id) REFERENCES purchase(id),
                             CONSTRAINT fk_stamp_reverses FOREIGN KEY (reverses_entry_id) REFERENCES stamp_entry(id)
);

CREATE TABLE reward (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        customer_id BIGINT NOT NULL,
                        completed_card_id BIGINT NOT NULL UNIQUE,
                        status VARCHAR(20) NOT NULL,
                        earned_at DATETIME(6) NOT NULL,
                        redeemed_at DATETIME(6) NULL,
                        CONSTRAINT fk_reward_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
                        CONSTRAINT fk_reward_card FOREIGN KEY (completed_card_id) REFERENCES loyalty_card(id)
);