# Daya FabricFlow ERP

Smart Fabric & Inventory Management System — an enterprise ERP platform for fabric roll tracking, inventory, procurement, production, warehouse, and quality management.

[![Backend: Spring Boot 3](https://img.shields.io/badge/Backend-Spring%20Boot%203-green?logo=spring)](https://spring.io/projects/spring-boot)
[![Frontend: React](https://img.shields.io/badge/Frontend-React%2018-blue?logo=react)](https://react.dev/)
[![Language: Java 21](https://img.shields.io/badge/Language-Java%2021-orange?logo=java)](https://openjdk.java.net/)
[![Database: PostgreSQL / Oracle](https://img.shields.io/badge/DB-PostgreSQL%20%7C%20Oracle-blue?logo=postgresql)](https://www.postgresql.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 🤝 How It Helps Your Business

**Daya FabricFlow ERP** digitizes the end-to-end flow of fabric rolls — from goods receipt and warehouse storage through production, quality inspection, material issue, and consumption. Instead of paper logs and scattered spreadsheets, your company gets one source of truth for every roll of fabric, every purchase order, and every production job.

### Business Benefits

| Benefit | Impact |
|---------|--------|
| **Real-time inventory visibility** | Know exactly how much fabric is on hand, where it is, and whether it is available for production — no more over-ordering or stock-outs. |
| **Faster goods receipt** | Receive and inspect incoming fabric rolls quickly with barcode/QR scanning, reducing dock-to-stock time. |
| **Reduced waste & loss** | Track every roll from receipt to consumption, so nothing goes missing and quality issues are caught early. |
| **Better production planning** | Production orders are linked to real inventory, so you can schedule jobs confidently and avoid delays. |
| **Supplier & procurement control** | Manage quotations, purchase orders, and supplier performance in one place. |
| **Quality assurance** | Record inspections and non-conformance reports (NCR) so defective fabric never reaches production. |
| **Role-based security** | Each user sees only what their role allows, with full audit trails for compliance. |
| **Instant reporting** | Export stock, movements, and production reports to Excel or PDF for management and auditors. |

---

## 📸 Screenshot

<img src="Screenshots/1.png" width="700" alt="Daya FabricFlow ERP Dashboard"/>

---

## ✨ Features & Functionalities

### Dashboard
- KPI cards and charts for stock levels, open purchase orders, production orders, and quality alerts.

### Inventory Management
- Real-time stock balance per fabric roll and material.
- Track stock across multiple warehouses and locations.

### Goods Receipt
- Receive incoming fabric rolls against purchase orders.
- Inspect and record roll condition, quantity, and batch details.

### Material Issues & Consumption
- Issue fabric and materials to production orders.
- Record actual consumption against planned usage.

### Production Orders
- Create, schedule, and track manufacturing orders from start to finish.
- Link production output to inventory and material consumption.

### Procurement & Suppliers
- Manage quotations, purchase orders, and supplier master data.
- Track order status from request to delivery.

### Warehouse Operations
- Transfer stock between warehouses and locations.
- Record stock movements, reservations, and adjustments.

### Quality Management
- Run inspections on received and in-process fabric.
- Log non-conformance reports (NCR) for defective materials.

### Barcode / QR Scanner
- Scan fabric roll labels to instantly open roll details and update status.

### Reports & Exports
- Export inventory, movement, and production data to Excel (Apache POI) and PDF (OpenPDF).

### Authentication & Security
- JWT-based login with role-based access control (RBAC).
- Login history and audit logging for traceability.

---

## 🏢 How to Work with Your Company Business Process

Follow this flow to run your fabric business through Daya FabricFlow ERP:

### 1. Set Up Master Data
- Add your **warehouses** and storage locations.
- Create **material masters** (fabric types, colors, widths, UoM).
- Register **suppliers** and **users** with their roles.

### 2. Procurement (Buy Fabric)
- Create a **Purchase Order** for the fabric you need.
- Send **quotations** to suppliers and compare offers.
- Approve the PO and track it until delivery.

### 3. Goods Receipt (Receive Fabric)
- When fabric arrives, create a **Goods Receipt** against the PO.
- Scan or enter each roll's details (length, width, color, batch).
- Run an **inspection** and record the result.
- Accepted stock is added to inventory; rejected stock is flagged via an **NCR**.

### 4. Inventory & Warehouse
- View real-time **stock on hand** by roll, material, or warehouse.
- Move stock between warehouses with **transfers**.
- Reserve fabric for upcoming orders; record **adjustments** for finds or losses.

### 5. Production (Make Goods)
- Create a **Production Order** for the item to be manufactured.
- Issue the required fabric and materials to the order.
- Record **consumption** as work progresses.
- Receive finished output back into inventory.

### 6. Quality & Reporting
- Schedule **inspections** at receipt and during production.
- Log **non-conformance reports** when quality falls below standard.
- Export **Excel/PDF reports** for stock valuation, production output, and supplier performance.

---

## 📁 Project Structure

```
Daya FabricFlow ERP/
├── backend/                      # Spring Boot Java 21 backend
│   └── src/main/java/com/dayafabricflow/
│       ├── auth/                 # Authentication, JWT, security
│       ├── common/               # API base, config, exceptions, utils
│       ├── goodsreceipt/         # Goods receipt processing
│       ├── inventory/            # Inventory & stock management
│       ├── material/             # Material masters
│       ├── notification/         # Notifications
│       ├── procurement/          # Purchase orders, quotations, suppliers
│       ├── production/           # Production orders
│       ├── quality/              # Inspections, NCR
│       ├── reporting/            # Reports & exports (Excel/PDF)
│       ├── reservation/          # Stock reservations
│       ├── supplier/             # Supplier management
│       └── warehouse/            # Warehouses, transfers, movements
├── frontend/                     # React + TypeScript Vite frontend
│   ├── src/
│   │   ├── pages/                # Dashboard, Inventory, Materials, POs, etc.
│   │   ├── components/, hooks/, api/, types/, layouts/
│   │   └── App.tsx, main.tsx
│   ├── public/                   # Static assets (logo, auth background)
│   └── dist/                     # Production build
├── database/                     # SQL migrations & seed data
├── docs/                         # Documentation
├── infrastructure/               # Dockerfiles, Nginx, monitoring configs
├── Screenshots/                  # UI screenshots
├── Assets/                       # Brand assets (Daya logo)
├── docker-compose.yml            # Multi-service local stack
├── .env.example                  # Environment variable template
└── run-all.sh                    # One-shot local run helper
```

---

## 🛠️ Getting Started

### Prerequisites

- Java 21+
- Node.js 18+ and npm
- Docker & Docker Compose
- Maven 3.9+

### Option 1: Docker Compose (recommended)

```bash
cd "Daya FabricFlow ERP"
cp .env.example .env
# Edit .env with your secrets (JWT_SECRET, DB passwords, etc.)
docker compose up -d
```

- Backend API: `http://localhost:8080`
- Frontend: `http://localhost:5173`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option 2: Local run with run-all.sh

```bash
chmod +x run-all.sh
./run-all.sh
```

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
npm run dev      # dev server on :5173
npm run build    # production build
```

---

## 🧪 Testing

```bash
# Backend
cd backend
mvn test

# Frontend
cd frontend
npm install
npm run test
```

---

## 📦 API Documentation

Open Swagger UI once the backend is running:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI spec: `http://localhost:8080/v3/api-docs`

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
