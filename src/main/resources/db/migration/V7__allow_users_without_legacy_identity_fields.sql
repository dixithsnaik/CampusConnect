DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'users'
          AND column_name = 'identity_type'
    ) THEN
        ALTER TABLE users
            ALTER COLUMN identity_type DROP NOT NULL;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'users'
          AND column_name = 'institutional_id'
    ) THEN
        ALTER TABLE users
            ALTER COLUMN institutional_id DROP NOT NULL;
    END IF;
END
$$;
