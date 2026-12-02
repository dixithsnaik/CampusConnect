ALTER TABLE users
    ADD COLUMN full_name VARCHAR(255),
    ADD COLUMN profile_picture_url VARCHAR(2048);

UPDATE users AS user_account
SET full_name = COALESCE(user_account.full_name, student.full_name),
    phone_number = COALESCE(user_account.phone_number, student.phone_number)
FROM students AS student
WHERE student.user_id = user_account.id;

UPDATE users AS user_account
SET full_name = COALESCE(user_account.full_name, officer.full_name),
    phone_number = COALESCE(user_account.phone_number, officer.phone_number),
    department = COALESCE(user_account.department, officer.department),
    designation = COALESCE(user_account.designation, officer.designation)
FROM officers AS officer
WHERE officer.user_id = user_account.id;
