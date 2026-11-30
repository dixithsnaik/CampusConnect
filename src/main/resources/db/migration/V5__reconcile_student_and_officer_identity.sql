ALTER TABLE students
    ADD COLUMN IF NOT EXISTS full_name VARCHAR(255),
    ADD COLUMN IF NOT EXISTS phone_number VARCHAR(255),
    ADD COLUMN IF NOT EXISTS institutional_id VARCHAR(255);

ALTER TABLE officers
    ADD COLUMN IF NOT EXISTS full_name VARCHAR(255),
    ADD COLUMN IF NOT EXISTS phone_number VARCHAR(255),
    ADD COLUMN IF NOT EXISTS institutional_id VARCHAR(255);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'users'
          AND column_name = 'name'
    ) THEN
        UPDATE students AS student
        SET full_name = COALESCE(student.full_name, account.name),
            phone_number = COALESCE(student.phone_number, account.phone_number),
            institutional_id = COALESCE(student.institutional_id, account.institutional_id)
        FROM users AS account
        WHERE student.user_id = account.id;

        UPDATE officers AS officer
        SET full_name = COALESCE(officer.full_name, account.name),
            phone_number = COALESCE(officer.phone_number, account.phone_number),
            institutional_id = COALESCE(officer.institutional_id, account.institutional_id)
        FROM users AS account
        WHERE officer.user_id = account.id;
    END IF;
END
$$;

ALTER TABLE students
    ALTER COLUMN full_name SET NOT NULL,
    ALTER COLUMN institutional_id SET NOT NULL;

ALTER TABLE officers
    ALTER COLUMN full_name SET NOT NULL,
    ALTER COLUMN institutional_id SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'students'::regclass
          AND contype = 'u'
          AND pg_get_constraintdef(oid) = 'UNIQUE (institutional_id)'
    ) THEN
        ALTER TABLE students
            ADD CONSTRAINT uk_students_institutional_id UNIQUE (institutional_id);
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'officers'::regclass
          AND contype = 'u'
          AND pg_get_constraintdef(oid) = 'UNIQUE (institutional_id)'
    ) THEN
        ALTER TABLE officers
            ADD CONSTRAINT uk_officers_institutional_id UNIQUE (institutional_id);
    END IF;
END
$$;
