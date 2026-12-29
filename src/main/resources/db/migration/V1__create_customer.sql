CREATE TABLE customer (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          public_id CHAR(36) NOT NULL UNIQUE,
                          name VARCHAR(100) NOT NULL,
                          mobile VARCHAR(15) NOT NULL UNIQUE,
                          created_at DATETIME(6) NOT NULL
);