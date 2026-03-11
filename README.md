# Daya FabricFlow ERP

Smart Fabric & Inventory Management System — an enterprise ERP platform for fabric roll tracking, inventory, procurement, production, warehouse, and quality management.

[![Backend: Spring Boot 3](https://img.shields.io/badge/Backend-Spring%20Boot%203-green?logo=spring)](https://spring.io/projects/spring-boot)
[![Frontend: React](https://img.shields.io/badge/Frontend-React%2018-blue?logo=react)](https://react.dev/)
[![Language: Java 21](https://img.shields.io/badge/Language-Java%2021-orange?logo=java)](https://openjdk.java.net/)
[![Database: PostgreSQL / Oracle](https://img.shields.io/badge/DB-PostgreSQL%20%7C%20Oracle-blue?logo=postgresql)](https://www.postgresql.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 📸 Screenshots

<table>
  <tr>
    <td><img src="Screenshots/1.png" width="200"/></td>
    <td><img src="Screenshots/2.png" width="200"/></td>
    <td><img src="Screenshots/3.png" width="200"/></td>
    <td><img src="Screenshots/4.png" width="200"/></td>
  </tr>
  <tr>
    <td><img src="Screenshots/5.png" width="200"/></td>
    <td><img src="Screenshots/6.png" width="200"/></td>
    <td><img src="Screenshots/7.png" width="200"/></td>
    <td><img src="Screenshots/8.png" width="200"/></td>
  </tr>
  <tr>
    <td><img src="Screenshots/9.png" width="200"/></td>
    <td><img src="Screenshots/10.png" width="200"/></td>
    <td><img src="Screenshots/11.png" width="200"/></td>
    <td></td>
  </tr>
</table>

---

## 🚀 Overview

**Daya FabricFlow ERP** is a full-stack enterprise resource planning system built for textile and fabric manufacturing operations. It digitizes the end-to-end flow of fabric rolls — from goods receipt and warehouse storage through production, quality inspection, material issue, and consumption — with role-based access, barcode/QR scanning, reporting, and Excel/PDF export.

### Tech Stack

| Layer | Technology |
|-------|------------|
| **Backend** | Spring Boot 3.4.3, Java 21 |
| **Security** | Spring Security + JWT (JJWT) |
| **Data Access** | Spring Data JPA, Spring Data JDBC, Flyway migrations |
| **Databases** | PostgreSQL (primary), Oracle 23ai (optional profile) |
| **API Docs** | SpringDoc OpenAPI / Swagger UI |
| **Messaging** | RabbitMQ |
| **Caching / Sessions** | Redis |
| **Observability** | Micrometer + Prometheus, Grafana |
| **Frontend** | React 18, TypeScript, Vite |
| **UI Framework** | Material UI (MUI), Tailwind CSS |
| **State / Data** | TanStack React Query, React Hook Form, Zod, Recharts |
| **Testing** | JUnit, Spring Boot Test, Vitest, React Testing Library |
| **DevOps** | Docker, Docker Compose, Nginx |


## 📁 Project Structure

```
Daya FabricFlow ERP/
├── backend/                      # Spring Boot Java 21 backend
│   └── src/main/java/com/dayafabricflow/
│       ├── auth/                 # Authentication, login history, JWT, security
│       ├── common/               # API base, config, exceptions, utils
│       ├── goodsreceipt/         # Goods receipt processing
│       ├── inventory/            # Inventory & stock management
│       ├── material/             # Material masters
│       ├── notification/         # Notifications
│       ├── procurement/          # Purchase orders, quotations, suppliers
│       ├── production/           # Production orders
│       ├── quality/              # Inspections, NCR (non-conformance reports)
│       ├── reporting/            # Reports & exports (Excel/PDF)
│       ├── reservation/          # Stock reservations
│       ├── supplier/             # Supplier management
│       └── warehouse/            # Warehouses, transfers, movements, adjustments
├── frontend/                     # React + TypeScript Vite frontend
│   ├── src/
│   │   ├── pages/                # Dashboard, Inventory, Materials, POs, etc.
│   │   ├── components/           # Reusable UI components
│   │   ├── hooks/, api/, types/, layouts/
│   │   └── App.tsx, main.tsx
│   ├── public/                   # Static assets (logo, auth background)
│   └── dist/                     # Production build
├── database/                     # SQL migrations & seed data
├── docs/                         # Documentation
├── infrastructure/               # Dockerfiles, Nginx, monitoring configs
├── Screenshots/                  # UI screenshots (1.png – 11.png)
├── Assets/                       # Brand assets (Daya logo)
├── docker-compose.yml            # Multi-service local stack
├── .env.example                  # Environment variable template
└── run-all.sh                    # One-shot local run helper
```

---

## ✨ Key Features

- **Dashboard** — KPI cards and charts for stock, orders, and production overview
- **Inventory** — Real-time stock levels and fabric roll tracking
- **Goods Receipt** — Receive and inspect incoming fabric rolls
- **Material Issues & Consumption** — Issue materials to production and track consumption
- **Production Orders** — Create and manage manufacturing orders
- **Procurement** — Purchase orders, quotations, and supplier management
- **Warehouse** — Transfers, movements, reservations, and adjustments across warehouses
- **Quality** — Inspections and non-conformance reports (NCR)
- **Barcode / QR Scanner** — Scan fabric roll labels via ZXing integration
- **Reports** — Export data to Excel (Apache POI) and PDF (OpenPDF)
- **Authentication & RBAC** — JWT-based login with roles and permissions
- **Audit** — Login history and change tracking


## 🛠️ Getting Started

### Prerequisites

- Java 21+
- Node.js 18+ and npm
- Docker & Docker Compose (for PostgreSQL, Redis, RabbitMQ)
- Maven 3.9+

### Option 1: Docker Compose (recommended)

```bash
# Clone the repo
git clone <repository-url>
cd "Daya FabricFlow ERP"

# Copy environment config
cp .env.example .env
# Edit .env with your secrets (JWT_SECRET, DB passwords, etc.)

# Start the full stack
docker compose up -d
```

Services:
- Backend API: `http://localhost:8080`
- Frontend: `http://localhost:5173` (or proxied via Nginx on port 80)
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`
- RabbitMQ: `localhost:5672` (management UI on 15672)

### Option 2: Local run with run-all.sh

```bash
chmod +x run-all.sh
./run-all.sh
```

This starts PostgreSQL via Docker, then runs the Spring Boot backend and Vite frontend together.

### Backend only

```bash
cd backend
mvn -DskipTests package
java -jar target/fabricflow-erp-1.0.0.jar \
  --spring.profiles.active=local \
  --spring.datasource.url=jdbc:postgresql://localhost:5432/fabricflow \
  --spring.datasource.username=fabricflow \
  --spring.datasource.password=fabricflow_dev
```

### Frontend only

```bash
cd frontend
npm install
npm run dev   # dev server on :5173
npm run build # production build
```

---

## 🧪 Testing

```bash
# Backend tests
cd backend
mvn test

# Frontend tests
cd frontend
npm install
npm run test
```

---

## 📦 API Documentation

Once the backend is running, open Swagger UI:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI spec is available at `http://localhost:8080/v3/api-docs`.

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "feat: add your feature"`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

---

## 🙌 Acknowledgments

Built with ❤️ using Spring Boot, React, Material UI, and the Daya FabricFlow ERP open-source community.
