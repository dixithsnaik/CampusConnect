# CampusConnect

## Run with Docker Compose

Make sure Docker Desktop is running and create `.env` from `example.env`. Set
the database password and real Brevo SMTP credentials if you need email
delivery. The local `.env` also configures the API version, JWT signing key,
frontend URL, allowed CORS origin, and initial admin credentials. Set
`ADMIN_EMAIL` and `ADMIN_PASSWORD` before the first deployment. The backend
creates that account only when the database has no `ADMIN` role; later starts
leave existing admin accounts unchanged. From the project directory, build and
start the application and database:

```powershell
docker compose up --build -d
```

Login and registration set access, refresh, and role cookies. Access and refresh
tokens are HttpOnly; the API response includes the user role and
`detailsSubmitted` flag. Students and placement officers who have not completed
their profile are directed to role-specific details forms. Flyway applies new
schema changes, including V8 for officer profile completion, on startup.

Follow the backend logs with:

```powershell
docker compose logs -f backend
```

Press **Ctrl+C** to stop following logs; this does not stop the containers.

## Development mode with automatic reload

For development, start the backend in the Maven build image and enable Compose
Watch:

```powershell
docker compose -f compose.yaml -f compose.dev.yaml up --build --watch
```

Compose watches `src` and `pom.xml`, then rebuilds and recreates the backend
when either changes. Keep this command running while you work; press **Ctrl+C**
to stop it.

## Rebuild after code changes (default image)

The default Docker image contains a packaged copy of the application, so
saving source files does not update the running container. After changing code,
rebuild and recreate the backend container:

```powershell
docker compose up --build -d backend
```

To restart the existing container without rebuilding its image, run:

```powershell
docker compose restart backend
```

That only restarts the existing image; it does not include new source changes.
Refresh your browser page after the backend is back up.

To stop the services, run `docker compose down`. The database's named volume is
preserved.

# New Package adding 

```powershell
.\mvnw.cmd -U dependency:resolve
```

# Strat dev instance
```powerShell
docker compose -f compose.yaml -f compose.dev.yaml up --build --watch
```

# Clean data in db
```powerShell
docker compose cp .\scripts\clean-db.sql postgres:/tmp/clean-db.sql
docker compose exec postgres psql -U campusconnect -d campusconnect -v ON_ERROR_STOP=1 -f /tmp/clean-db.sql
```

# Database relationship diagram

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR password_hash
    }
    STUDENTS {
        BIGINT user_id PK, FK
        BIGINT class_id FK
        VARCHAR full_name
        VARCHAR phone_number
        VARCHAR institutional_id UK
        VARCHAR resume_name
        VARCHAR resume_url
        VARCHAR linkedin_url
        VARCHAR github_url
    }
    OFFICERS {
        BIGINT user_id PK, FK
        VARCHAR full_name
        VARCHAR phone_number
        VARCHAR institutional_id UK
        VARCHAR department
        VARCHAR designation
    }
    ACADEMIC_BATCHES {
        BIGINT id PK
        VARCHAR name UK
        SMALLINT start_year
        SMALLINT end_year
        DATE graduation_date
    }
    ACADEMIC_CLASSES {
        BIGINT id PK
        BIGINT batch_id FK
        VARCHAR class_name
        VARCHAR section
    }
    STUDENT_TECHNICAL_INTERESTS {
        BIGINT student_user_id PK, FK
        VARCHAR interest PK
    }
    REFRESH_TOKENS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR token_hash UK
        TIMESTAMPTZ expires_at
        BOOLEAN revoked
    }
    USER_ROLES {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR role_name
        BIGINT assigned_by FK
        TIMESTAMPTZ assigned_at
    }
    ROLE_ASSIGNMENT_REQUESTS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR role_name
        BIGINT requested_by FK
        VARCHAR status
        BIGINT reviewed_by FK
        TIMESTAMPTZ requested_at
        TIMESTAMPTZ reviewed_at
    }
    STUDENT_ALUMNI_STATUS {
        BIGINT user_id PK, FK
        BIGINT batch_id FK
        DATE graduation_date
        BOOLEAN is_alumni
    }

    USERS ||--o| STUDENTS : profile
    USERS ||--o| OFFICERS : profile
    ACADEMIC_BATCHES ||--o{ ACADEMIC_CLASSES : contains
    ACADEMIC_CLASSES o|--o{ STUDENTS : includes
    STUDENTS ||--o{ STUDENT_TECHNICAL_INTERESTS : has
    USERS ||--o{ REFRESH_TOKENS : owns
    USERS ||--o{ USER_ROLES : has
    USERS o|--o{ USER_ROLES : assigned_by
    USERS ||--o{ ROLE_ASSIGNMENT_REQUESTS : target
    USERS ||--o{ ROLE_ASSIGNMENT_REQUESTS : requested_by
    USERS o|--o{ ROLE_ASSIGNMENT_REQUESTS : reviewed_by
    STUDENTS ||--|| STUDENT_ALUMNI_STATUS : status_view
    ACADEMIC_BATCHES o|--o{ STUDENT_ALUMNI_STATUS : determines
```

`STUDENT_ALUMNI_STATUS` is a database view, not a stored table. It marks a student as an alumnus when the batch's configured `graduation_date` is reached. Deleting a user cascades to their profile, roles, role requests, interests, and refresh tokens.

# Fetch the live database schema

```powerShell
docker compose exec postgres pg_dump -U campusconnect -d campusconnect --schema-only --no-owner --no-privileges
```
