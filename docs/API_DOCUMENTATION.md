# REST API Documentation — Daya FabricFlow ERP

**Base URL:** `/api/v1`  
**Interactive Docs:** `http://localhost:8080/swagger-ui.html` | OpenAPI JSON: `http://localhost:8080/v3/api-docs`  
**Auth Header:** `Authorization: Bearer <accessToken>`  
**Standard Envelope:**
```json
{
  "success": true,
  "message": "OK",
  "data": {},
  "timestamp": "2026-12-01T16:00:00Z"
}
```

---

## 1. Authentication (`/api/v1/auth`)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/login` | Authenticate username/password (+ optional MFA PIN), returns access + refresh token |
| POST | `/auth/refresh` | Rotate refresh token and issue new JWT access token |
| POST | `/auth/logout` | Revoke active refresh tokens |
| POST | `/auth/forgot-password` | Generate password reset token |
| POST | `/auth/reset-password` | Apply new password using reset token |
| GET | `/auth/me` | Return authenticated user profile, roles, and permissions |
| POST | `/auth/mfa/toggle` | Toggle MFA PIN requirement for current user |

## 2. Suppliers & Materials (`/api/v1/suppliers`, `/api/v1/materials`)
- `GET /suppliers`, `GET /suppliers/{id}`, `POST /suppliers`, `PUT /suppliers/{id}`, `PATCH /suppliers/{id}/status`, `POST /suppliers/{id}/contacts`
- `GET /materials`, `GET /materials/{id}`, `POST /materials`, `PUT /materials/{id}`, `GET /materials/categories`, `GET /materials/uoms`, `GET /materials/conversions`, `GET /materials/convert`

## 3. Procurement (`/api/v1/purchase-requisitions`, `/api/v1/purchase-orders`, `/api/v1/quotations`)
- `GET/POST /purchase-requisitions`, `POST /purchase-requisitions/{id}/submit`, `POST /purchase-requisitions/{id}/approve`
- `GET/POST /purchase-orders`, `POST /purchase-orders/{id}/approve`, `POST /purchase-orders/{id}/confirm`, `POST /purchase-orders/{id}/cancel`, `GET /purchase-orders/{id}/pdf`
- `GET/POST /quotations`

## 4. Goods Receiving, Rolls & Quality
- `GET/POST /goods-receipts`, `GET /goods-receipts/{id}`, `POST /goods-receipts/{id}/confirm`, `GET /goods-receipts/{id}/labels-pdf`
- `GET /fabric-rolls`, `GET /fabric-rolls/{id}`, `GET /fabric-rolls/barcode/{code}`, `GET /fabric-rolls/{id}/history`, `GET /fabric-rolls/{id}/barcode`, `GET /fabric-rolls/{id}/qrcode`
- `GET/POST /quality/inspections`, `POST /quality/inspections/{id}/complete`, `GET/POST /quality/ncr`, `POST /quality/ncr/{id}/actions`, `POST /quality/ncr/{id}/close`

## 5. Warehouses, Inventory, Reservations & Production
- `GET/POST /warehouses`, `GET /warehouses/locations`, `GET/POST /warehouses/{id}/locations`, `POST /warehouses/put-away`
- `GET /inventory/balances`, `GET /inventory/available`, `GET /inventory/transactions`, `GET /inventory/low-stock`, `GET/POST /inventory/adjustments`, `POST /inventory/adjustments/{id}/approve`, `GET/POST /inventory/transfers`, `POST /inventory/transfers/{id}/{approve|dispatch|receive}`, `GET/POST /inventory/cycle-counts`
- `GET/POST /reservations`, `GET /reservations/recommend`, `POST /reservations/{id}/release`
- `GET/POST /production-orders`, `GET /production-orders/{id}/materials`, `GET/POST /material-issues`, `GET /material-issues/{id}/pdf`, `GET/POST /material-returns`, `GET/POST /material-consumption`

## 6. Reports, Admin & Notifications
- `GET /reports/dashboard`, `/reports/inventory`, `/reports/valuation`, `/reports/purchasing`, `/reports/quality`, `/reports/suppliers`, `/reports/wastage`, `/reports/export/excel`, `/reports/export/pdf`
- `GET/POST /admin/users`, `PATCH /admin/users/{id}/status`, `PUT /admin/users/{id}/roles`, `GET /admin/roles`, `GET /admin/permissions`, `GET /admin/login-history`, `GET /admin/audit-logs`, `GET/PUT /admin/settings`
- `GET /notifications`, `POST /notifications/{id}/read`, `POST /notifications/read-all`
