ALTER TABLE users
    ADD COLUMN phone_number VARCHAR(255),
    ADD COLUMN department VARCHAR(150),
    ADD COLUMN designation VARCHAR(150),
    ADD COLUMN details_submitted BOOLEAN NOT NULL DEFAULT FALSE;
