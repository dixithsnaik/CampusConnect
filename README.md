# CampusConnect

## Run with Docker Compose

Make sure Docker Desktop is running and the root `.env` file defines
`DB_PASSWORD`. From the project directory, build and start the application and
database:

```powershell
docker compose up --build -d
```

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
