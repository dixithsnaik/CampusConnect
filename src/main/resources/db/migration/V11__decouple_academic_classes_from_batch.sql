ALTER TABLE academic_classes
    DROP CONSTRAINT uk_academic_classes_batch_class_section;

ALTER TABLE academic_classes
    ALTER COLUMN batch_id DROP NOT NULL;

CREATE UNIQUE INDEX uk_academic_classes_batch_class_section
    ON academic_classes (batch_id, class_name, section)
    WHERE batch_id IS NOT NULL;

CREATE UNIQUE INDEX uk_academic_classes_global_class_section
    ON academic_classes (class_name, section)
    WHERE batch_id IS NULL;

ALTER TABLE students
    ADD COLUMN batch_id BIGINT REFERENCES academic_batches(id) ON DELETE SET NULL;

UPDATE students student
SET batch_id = academic_class.batch_id
FROM academic_classes academic_class
WHERE student.class_id = academic_class.id
  AND academic_class.batch_id IS NOT NULL;

ALTER TABLE student_invites
    ADD COLUMN batch_id BIGINT REFERENCES academic_batches(id) ON DELETE RESTRICT;

UPDATE student_invites invite
SET batch_id = academic_class.batch_id
FROM academic_classes academic_class
WHERE invite.class_id = academic_class.id;

ALTER TABLE student_invites
    ALTER COLUMN batch_id SET NOT NULL;

CREATE INDEX idx_students_batch_id ON students(batch_id);
CREATE INDEX idx_student_invites_batch_id ON student_invites(batch_id);

CREATE OR REPLACE VIEW student_alumni_status AS
SELECT
    student.user_id,
    COALESCE(student.batch_id, academic_class.batch_id) AS batch_id,
    batch.graduation_date,
    COALESCE(CURRENT_DATE >= batch.graduation_date, FALSE) AS is_alumni
FROM students AS student
LEFT JOIN academic_classes AS academic_class ON academic_class.id = student.class_id
LEFT JOIN academic_batches AS batch
    ON batch.id = COALESCE(student.batch_id, academic_class.batch_id);
