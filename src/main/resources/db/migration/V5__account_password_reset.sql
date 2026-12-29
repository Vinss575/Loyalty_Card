ALTER TABLE customer_account
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE;