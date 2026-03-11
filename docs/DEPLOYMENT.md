# Deployment & Operations Guide — Daya FabricFlow ERP

## 1. Localhost Development Execution
### Prerequisites
- Java 21 (Eclipse Temurin JDK 21) & Maven 3.9+
- Node.js 20+ & npm
- Docker (for PostgreSQL 16 or Oracle Database 23ai Free)

### Start PostgreSQL Database
```bash
docker compose up -d postgres
```

### Start Backend (`:8080`)
```bash
cd backend
SPRING_PROFILE=local mvn spring-boot:run
```

### Start Frontend (`:5173`)
```bash
cd frontend
npm install
npm run dev
```

---

## 2. Full Stack Container Deployment
Copy `.env.example` to `.env`, set production secrets (`JWT_SECRET`, `DB_PASSWORD`, etc.), and launch:
```bash
cp .env.example .env
docker compose up -d --build
```
- **Nginx Gateway:** `http://localhost`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Prometheus:** `http://localhost:9090`
- **Grafana:** `http://localhost:3000`

### Oracle Database 23ai Enterprise Profile
```bash
docker compose --profile oracle up -d oracle-db
cd backend && SPRING_PROFILE=oracle java -jar target/fabricflow-erp-1.0.0.jar
```
Run the Oracle scripts under `database/migrations`, `database/indexes`, `database/views`, `database/triggers`, `database/functions`, `database/procedures`, `database/packages`, and `database/seed-data` against the `DAYA_FABRICFLOW` schema.
