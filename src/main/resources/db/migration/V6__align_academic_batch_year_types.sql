ALTER TABLE academic_batches
    ALTER COLUMN start_year TYPE INTEGER USING start_year::INTEGER,
    ALTER COLUMN end_year TYPE INTEGER USING end_year::INTEGER;
