import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AuthProvider, useAuth } from './hooks/useAuth';
import { ErpLayout } from './layouts/ErpLayout';
import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { SuppliersPage } from './pages/SuppliersPage';
import { MaterialsPage } from './pages/MaterialsPage';
import { CategoriesUomPage } from './pages/CategoriesUomPage';
import { RequisitionsPage } from './pages/RequisitionsPage';
import { PurchaseOrdersPage } from './pages/PurchaseOrdersPage';
import { QuotationsPage } from './pages/QuotationsPage';
import { GoodsReceiptsPage } from './pages/GoodsReceiptsPage';
import { InspectionsPage } from './pages/InspectionsPage';
import { NcrPage } from './pages/NcrPage';
import { WarehousesPage } from './pages/WarehousesPage';
import { FabricRollsPage } from './pages/FabricRollsPage';
import { ScannerPage } from './pages/ScannerPage';
import { InventoryPage } from './pages/InventoryPage';
import { MovementsPage } from './pages/MovementsPage';
import { ReservationsPage } from './pages/ReservationsPage';
import { TransfersPage } from './pages/TransfersPage';
import { AdjustmentsPage } from './pages/AdjustmentsPage';
import { ProductionOrdersPage } from './pages/ProductionOrdersPage';
import { MaterialIssuesPage } from './pages/MaterialIssuesPage';
import { ConsumptionPage } from './pages/ConsumptionPage';
import { ReportsPage } from './pages/ReportsPage';
import { UsersRolesPage, AuditLogsPage, SettingsPage } from './pages/AdminPages';

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, refetchOnWindowFocus: false } }
});

const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { user } = useAuth();
  return user ? <>{children}</> : <Navigate to="/login" replace />;
};

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route
              path="/"
              element={
                <ProtectedRoute>
                  <ErpLayout />
                </ProtectedRoute>
              }
            >
              <Route index element={<DashboardPage />} />
              <Route path="suppliers" element={<SuppliersPage />} />
              <Route path="materials" element={<MaterialsPage />} />
              <Route path="categories" element={<CategoriesUomPage />} />
              <Route path="requisitions" element={<RequisitionsPage />} />
              <Route path="purchase-orders" element={<PurchaseOrdersPage />} />
              <Route path="quotations" element={<QuotationsPage />} />
              <Route path="goods-receipts" element={<GoodsReceiptsPage />} />
              <Route path="inspections" element={<InspectionsPage />} />
              <Route path="ncr" element={<NcrPage />} />
              <Route path="warehouses" element={<WarehousesPage />} />
              <Route path="fabric-rolls" element={<FabricRollsPage />} />
              <Route path="scanner" element={<ScannerPage />} />
              <Route path="inventory" element={<InventoryPage />} />
              <Route path="movements" element={<MovementsPage />} />
              <Route path="reservations" element={<ReservationsPage />} />
              <Route path="transfers" element={<TransfersPage />} />
              <Route path="adjustments" element={<AdjustmentsPage />} />
              <Route path="production-orders" element={<ProductionOrdersPage />} />
              <Route path="material-issues" element={<MaterialIssuesPage />} />
              <Route path="consumption" element={<ConsumptionPage />} />
              <Route path="reports" element={<ReportsPage />} />
              <Route path="admin/users" element={<UsersRolesPage />} />
              <Route path="admin/audit" element={<AuditLogsPage />} />
              <Route path="admin/settings" element={<SettingsPage />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </QueryClientProvider>
  );
}

export default App;
