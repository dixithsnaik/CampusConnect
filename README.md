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

## Rebuild after code changes

The Docker image contains a packaged copy of the application, so saving source
files does not update the running container. After changing code, rebuild and
recreate the backend container:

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
