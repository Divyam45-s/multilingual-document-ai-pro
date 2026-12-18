# Multilingual Document AI Pro

A full-stack starter application for multilingual document summarization and key-information extraction, with user authentication, role-based access, admin screens, usage analytics and Docker-based local deployment.

## Stack
- Java 21, Spring Boot 3, Spring Security, JWT, Spring Data JPA, MySQL
- React 18, Vite, React Router, responsive CSS
- Google Gemini API integration (optional until a key is configured)
- Apache PDFBox and Apache POI for PDF/DOCX text extraction
- Docker Compose

## Run locally with Docker
1. Install Docker Desktop and start it.
2. Copy `.env.example` to `.env`.
3. Set strong unique values for `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, and `JWT_SECRET`. Add your Gemini key to `GEMINI_API_KEY` if you want AI generation.
4. From this folder run:
   ```bash
   docker compose up --build
   ```
5. Open http://localhost:8080. Backend API: http://localhost:8081/api. Swagger: http://localhost:8081/swagger-ui/index.html.

## First admin account
Register through the UI. By default, registrations receive `ROLE_USER`.
Promote a user to admin by connecting to MySQL and running:
```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your-email@example.com';
```
Then log out and log in again to receive an admin token. Alternatively, on a fresh database only, set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` in `.env` (12+ characters) before first startup. Remove those bootstrap variables after the admin account is created. Do not expose database access publicly.

## Important configuration
- `GEMINI_API_KEY` is optional for booting. AI endpoints return a clear configuration error until it is supplied.
- Do not commit `.env`, API keys, passwords, or production secrets.
- The included compose file is for local evaluation. For public deployment, use your hosting provider's private environment variables, managed database, HTTPS, restrictive CORS, persistent document storage, backups and rate limits.
- Uploaded files are stored in the backend container's `/app/uploads` directory. Add a persistent volume before using uploads in production.

## Security and production notes
This is a substantial, runnable starter rather than a security-audited production service. Before public use, add email verification, password reset delivery, refresh-token rotation/revocation, rate limiting, malware scanning, audit retention policies, object storage, backup/restore testing, monitoring and automated security tests. Never use default or sample secrets in production.

## Features
- Register/login with BCrypt password hashing and signed JWT access tokens
- USER and ADMIN roles (MODERATOR is included as a supported role value)
- User dashboard and admin dashboard with user/document/AI usage metrics
- User-scoped document list, upload, delete and summary history
- PDF, DOCX and TXT text extraction
- Gemini-powered summary, translation and key-point extraction
- Admin user listing, enable/disable and role management
- Activity log and AI usage log
- Larger, high-contrast key information display
