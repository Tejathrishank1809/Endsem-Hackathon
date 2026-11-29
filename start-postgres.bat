@echo off
docker compose up -d
if errorlevel 1 (echo Failed to start PostgreSQL. Ensure Docker Desktop is running.& exit /b 1)
echo PostgreSQL is starting on localhost:5432
