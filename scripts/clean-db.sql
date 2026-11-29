-- Deletes application data while keeping tables, indexes, constraints, and Flyway history.
-- Run only against the database you intend to empty.
BEGIN;

TRUNCATE TABLE public.refresh_tokens, public.users RESTART IDENTITY;

COMMIT;
