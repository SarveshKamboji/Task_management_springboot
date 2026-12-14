# Continuous Deployment (CD) Guide — Docker Hub & Render

This repository includes an automated GitHub Actions CD pipeline in [`.github/workflows/cd.yml`](.github/workflows/cd.yml) that runs on pushes to `main` and manual `workflow_dispatch` triggers.

## Pipeline Overview

1. **Build & Test (`build-and-test`)**: Runs `mvn -B -ntp clean verify` (unit/integration tests, Spring Boot repackaged JAR build, and JaCoCo 50% line coverage check) and uploads `target/TaskManagementSys-0.0.1-SNAPSHOT.jar`.
2. **Docker Build & Push (`build-and-push-docker`)**: Builds the multi-stage image defined in [`Dockerfile`](Dockerfile) and pushes `<DOCKERHUB_USERNAME>/task-management-springboot:latest` and `sha-<commit>` to Docker Hub.
3. **Render Deploy & Verification (`deploy-render`)**: Triggers the Render Deploy Hook and, if `RENDER_SERVICE_URL` is set, polls `/actuator/health`, `/api/users`, and `/api/tasks` until the new deployment is live.

---

## 1. GitHub Repository Secrets & Variables

Configure these in **GitHub Repository → Settings → Secrets and variables → Actions**:

### Secrets (Required)
| Name | Description |
| :--- | :--- |
| `DOCKERHUB_USERNAME` | Your Docker Hub username |
| `DOCKERHUB_TOKEN` | Docker Hub Access Token (with Read & Write permissions) |
| `RENDER_DEPLOY_HOOK_URL` | Render Web Service Deploy Hook URL (`https://api.render.com/deploy/srv-...`) |

### Variables (Optional, Recommended for Automated Smoke Tests)
| Name | Description |
| :--- | :--- |
| `RENDER_SERVICE_URL` | Public Render URL, e.g. `https://task-management-springboot.onrender.com` |

---

## 2. Render Web Service & Database Setup

1. **Provision a Managed MySQL Database** (e.g., TiDB Cloud, Aiven, or Railway MySQL) — or PostgreSQL if preferred.
2. **Create a Render Web Service**:
   - Choose **Deploy an existing image from a registry**.
   - Image URL: `docker.io/<DOCKERHUB_USERNAME>/task-management-springboot:latest`.
   - Health Check Path: `/actuator/health`.
3. **Configure Environment Variables on Render**:
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - **If using MySQL with individual parameters**:
     - `DB_HOST` = `<mysql-host>`
     - `DB_PORT` = `3306` (or your provider's port, e.g. `4000` for TiDB Cloud)
     - `DB_NAME` = `task_management_sys`
     - `DB_SSL_MODE` = `VERIFY_IDENTITY` (or `REQUIRED` / `PREFERRED` depending on your MySQL host)
     - `DB_USERNAME` = `<mysql-user>`
     - `DB_PASSWORD` = `<mysql-password>`
   - **Or if using a full JDBC URL (MySQL or PostgreSQL)**:
     - `DB_URL` = `jdbc:mysql://<host>:<port>/<db>?sslMode=VERIFY_IDENTITY` (or `jdbc:postgresql://<host>:<port>/<db>`)
     - `DB_USERNAME` = `<db-user>`
     - `DB_PASSWORD` = `<db-password>`
4. Copy the **Deploy Hook** URL from **Render Service → Settings → Deploy Hook** into GitHub Secrets as `RENDER_DEPLOY_HOOK_URL`.

---

## 3. Verifying the Public API

Replace `<RENDER_URL>` with your Render service URL:

```bash
# Health check
curl -i <RENDER_URL>/actuator/health

# Create a user
curl -i -X POST <RENDER_URL>/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com"}'

# List users
curl -i <RENDER_URL>/api/users

# Create a task (use userId returned above)
curl -i -X POST <RENDER_URL>/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Verify CD","description":"Test deployed API","priority":"HIGH","dueDate":"2099-12-31","userId":1}'

# List tasks
curl -i <RENDER_URL>/api/tasks
```

---

## 4. Monitoring Logs & Troubleshooting

- **Render Logs**: Open **Render Dashboard → Your Web Service → Logs** to inspect Spring Boot startup, Hibernate SQL/DDL, and runtime errors.
- **Common Issues**:
  - **Port binding timeout on Render**: Ensure `server.port=${PORT:8080}` is active (configured in both `application.properties` and `application-prod.properties`).
  - **Database connection / SSL error**: Verify `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_SSL_MODE` (or `DB_URL`) in Render Environment Variables and check that your MySQL firewall allows connections from Render outbound IPs (`0.0.0.0/0` or Render IP allowlist).
  - **Docker Hub push fails in GitHub Actions**: Confirm `DOCKERHUB_TOKEN` has Read/Write scope and `DOCKERHUB_USERNAME` is lowercase.
  - **Commit check fails on push to `main`**: `.github/workflows/commit-check.yml` enforces Conventional Commits (`feat:`, `fix:`, `ci:`, `build:`, `chore:`, `docs:`, etc.).
