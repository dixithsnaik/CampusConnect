-- PostgreSQL manual reset/reseed for academic batches and classes.
-- All student_invites are deleted; users and students are preserved.
-- Student class links are moved to matching seeded classes.
-- Run from the repository root in PowerShell:
-- Get-Content .\scripts\reset-and-seed-academic-data.sql -Raw | docker compose -f compose.yaml -f compose.dev.yaml exec -T postgres psql -v ON_ERROR_STOP=1 -U campusconnect -d campusconnect
BEGIN;

CREATE TEMP TABLE seed_academic_classes (
    class_name VARCHAR(100) NOT NULL,
    section VARCHAR(50) NOT NULL,
    PRIMARY KEY (class_name, section)
) ON COMMIT DROP;

INSERT INTO seed_academic_classes (class_name, section) VALUES
    ('Computer Science and Business Systems (CSBS)', 'R'),
    ('CS', 'A'),
    ('CS', 'B'),
    ('CS', 'C'),
    ('CS', 'D'),
    ('CS', 'E'),
    ('CS', 'F'),
    ('IS', 'A'),
    ('EI', 'A'),
    ('EI', 'B'),
    ('EI', 'C'),
    ('EC', 'A'),
    ('EC', 'B'),
    ('EC', 'C'),
    ('MEC', 'A'),
    ('Civil', 'A'),
    ('BCA', 'A'),
    ('MCS', 'A'),
    ('MTech', 'A'),
    ('PhD', 'A');

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM academic_classes AS existing_class
        WHERE EXISTS (
            SELECT 1
            FROM students
            WHERE students.class_id = existing_class.id
        )
        AND NOT EXISTS (
            SELECT 1
            FROM seed_academic_classes AS seeded_class
            WHERE seeded_class.class_name = existing_class.class_name
              AND seeded_class.section = existing_class.section
        )
    ) THEN
        RAISE EXCEPTION
            'Academic reset stopped: a referenced class has no matching replacement in the seed list.';
    END IF;
END
$$;

CREATE TEMP TABLE target_academic_batch (
    id BIGINT PRIMARY KEY
) ON COMMIT DROP;

WITH upserted_batch AS (
    INSERT INTO academic_batches (name, start_year, end_year, graduation_date)
    VALUES ('2021-2025', 2021, 2025, DATE '2025-07-25')
    ON CONFLICT (name) DO UPDATE
        SET start_year = EXCLUDED.start_year,
            end_year = EXCLUDED.end_year,
            graduation_date = EXCLUDED.graduation_date
    RETURNING id
)
INSERT INTO target_academic_batch (id)
SELECT id
FROM upserted_batch;

INSERT INTO academic_classes (batch_id, class_name, section)
SELECT target_batch.id, seeded_class.class_name, seeded_class.section
FROM target_academic_batch AS target_batch
CROSS JOIN seed_academic_classes AS seeded_class
ON CONFLICT (batch_id, class_name, section) DO NOTHING;

UPDATE students AS student
SET class_id = target_class.id
FROM academic_classes AS existing_class
JOIN seed_academic_classes AS seeded_class
  ON seeded_class.class_name = existing_class.class_name
 AND seeded_class.section = existing_class.section
CROSS JOIN target_academic_batch AS target_batch
JOIN academic_classes AS target_class
  ON target_class.batch_id = target_batch.id
 AND target_class.class_name = seeded_class.class_name
 AND target_class.section = seeded_class.section
WHERE student.class_id = existing_class.id;

DELETE FROM student_invites;

DELETE FROM academic_classes AS academic_class
WHERE NOT EXISTS (
    SELECT 1
    FROM target_academic_batch
    WHERE target_academic_batch.id = academic_class.batch_id
)
OR NOT EXISTS (
    SELECT 1
    FROM seed_academic_classes
    WHERE seed_academic_classes.class_name = academic_class.class_name
      AND seed_academic_classes.section = academic_class.section
);

DELETE FROM academic_batches AS academic_batch
WHERE NOT EXISTS (
    SELECT 1
    FROM target_academic_batch
    WHERE target_academic_batch.id = academic_batch.id
);

COMMIT;
