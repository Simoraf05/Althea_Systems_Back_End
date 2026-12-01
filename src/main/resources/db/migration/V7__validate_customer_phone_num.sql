ALTER TABLE customers
    ADD CONSTRAINT customers_phone_num_format
    CHECK (phone_num ~ '^[0-9]{10}$') NOT VALID;
