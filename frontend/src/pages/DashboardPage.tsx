import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { useAuth } from '../hooks/useAuth';
import {
  DollarSign, PackageCheck, ScrollText, ShieldAlert, ShoppingCart, ClipboardCheck,
  AlertTriangle, ArrowRight, Shield, Building, Users, Factory, CreditCard, Settings as SettingsIcon,
  Sparkles, TrendingUp, Activity
} from 'lucide-react';
import {
  ResponsiveContainer, AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip,
  BarChart, Bar, PieChart, Pie, Cell, Legend
} from 'recharts';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { KpiCard } from '../components/common/KpiCard';
import { StatusBadge } from '../components/common/StatusBadge';

const PIE_COLORS = ['#2563eb', '#7c3aed', '#059669', '#d97706', '#e11d48', '#0891b2'];

const ROLE_LABELS: Record<string, string> = {
  SYSTEM_ADMIN: 'System Administrator',
  ERP_MANAGER: 'ERP Manager',
  PROCUREMENT_MANAGER: 'Procurement Manager',
  PROCUREMENT_OFFICER: 'Procurement Officer',
  WAREHOUSE_MANAGER: 'Warehouse Manager',
  WAREHOUSE_OFFICER: 'Warehouse Officer',
  QUALITY_INSPECTOR: 'Quality Inspector',
  PRODUCTION_MANAGER: 'Production Manager',
  FINANCE_OFFICER: 'Finance Officer',
  AUDITOR: 'Auditor'
};

const ROLE_ICONS: Record<string, React.ReactNode> = {
  SYSTEM_ADMIN: <Shield className="w-4 h-4 text-blue-600" />,
  ERP_MANAGER: <Building className="w-4 h-4 text-indigo-600" />,
  PROCUREMENT_MANAGER: <ShoppingCart className="w-4 h-4 text-amber-600" />,
  PROCUREMENT_OFFICER: <ShoppingCart className="w-4 h-4 text-amber-600" />,
  WAREHOUSE_MANAGER: <Users className="w-4 h-4 text-emerald-600" />,
  WAREHOUSE_OFFICER: <Users className="w-4 h-4 text-emerald-600" />,
  QUALITY_INSPECTOR: <ClipboardCheck className="w-4 h-4 text-rose-600" />,
  PRODUCTION_MANAGER: <Factory className="w-4 h-4 text-violet-600" />,
  FINANCE_OFFICER: <CreditCard className="w-4 h-4 text-blue-700" />,
  AUDITOR: <SettingsIcon className="w-4 h-4 text-slate-600" />
};

const CHART_TOOLTIP_STYLE = {
  backgroundColor: 'rgba(15, 23, 42, 0.92)',
  borderColor: 'rgba(255, 255, 255, 0.15)',
  borderRadius: '14px',
  color: '#f8fafc',
  fontSize: '12px',
  boxShadow: '0 16px 40px -10px rgba(15, 23, 42, 0.45)',
  backdropFilter: 'blur(12px)'
};

export const DashboardPage: React.FC = () => {
  const { user } = useAuth();
  const roles = user?.roles ?? [];
  const roleKey = roles[0] || 'SYSTEM_ADMIN';
  const roleLabel = ROLE_LABELS[roleKey] || roleKey.replace(/_/g, ' ');
  const isAdmin = roles.includes('SYSTEM_ADMIN') || roles.includes('ERP_MANAGER');

  const { data, isLoading } = useQuery({
    queryKey: ['dashboard'],
    queryFn: async () => (await api.get('/reports/dashboard')).data.data
  });

  const { data: lowStock = [] } = useQuery({
    queryKey: ['low-stock'],
    queryFn: async () => (await api.get('/inventory/low-stock')).data.data
  });

  if (isLoading || !data) {
    return (
      <div className="p-12 rounded-3xl bg-white/75 backdrop-blur-xl border border-slate-200/70 text-center">
        <div className="inline-flex items-center gap-2.5 text-sm font-medium text-slate-500">
          <span className="w-2.5 h-2.5 rounded-full bg-blue-600 animate-ping" />
          Loading ERP analytics...
        </div>
      </div>
    );
  }

  const k = data.kpis;

  return (
    <div className="space-y-6">
      {/* Stylish Glassmorphic Command Header */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-slate-900 via-slate-900 to-indigo-950 p-6 sm:p-7 text-white shadow-[0_20px_50px_-15px_rgba(15,23,42,0.4)] border border-slate-800/80">
        <div className="pointer-events-none absolute -top-20 -right-16 w-72 h-72 rounded-full bg-blue-500/20 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-24 left-1/3 w-72 h-72 rounded-full bg-indigo-500/20 blur-3xl" />

        <div className="relative z-10 flex flex-col lg:flex-row lg:items-center lg:justify-between gap-5">
          <div className="space-y-2 min-w-0">
            <div className="flex flex-wrap items-center gap-2.5">
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/10 border border-white/15 backdrop-blur-md text-[11px] font-semibold text-blue-200">
                <Sparkles className="w-3.5 h-3.5 text-cyan-300" />
                Daya FabricFlow ERP
              </span>
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-emerald-400/15 border border-emerald-400/25 text-[11px] font-semibold text-emerald-200">
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                Live Ledger Synced
              </span>
            </div>

            <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight text-white">
              {roleLabel} Operations Dashboard
            </h1>
            <p className="text-xs sm:text-sm text-slate-300/85">
              Welcome back, <span className="font-semibold text-white">{user?.fullName || 'Operator'}</span> • Demo window: Dec 2024 – Jan 2026
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2.5 shrink-0">
            <span className="inline-flex items-center gap-2 px-3.5 py-2 rounded-xl text-xs font-semibold border bg-white/10 border-white/20 text-white backdrop-blur-md">
              <span className="w-6 h-6 rounded-lg bg-white flex items-center justify-center shrink-0">
                {ROLE_ICONS[roleKey] || <Shield className="w-4 h-4 text-blue-600" />}
              </span>
              <span>{roleLabel}</span>
            </span>

            {isAdmin && (
              <>
                <Link
                  to="/goods-receipts"
                  className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-xl bg-white/10 hover:bg-white/20 border border-white/20 text-xs font-semibold text-white backdrop-blur-md transition-all"
                >
                  Receive GRN
                </Link>
                <Link
                  to="/purchase-orders"
                  className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-xl bg-gradient-to-r from-blue-500 to-indigo-600 hover:from-blue-600 hover:to-indigo-700 text-white text-xs font-semibold shadow-lg shadow-blue-600/30 border border-white/15 transition-all"
                >
                  + New Purchase Order
                </Link>
              </>
            )}
          </div>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4">
        <KpiCard
          title="Inventory Value"
          value={`$${Number(k.totalInventoryValue).toLocaleString()}`}
          subtitle={`${k.totalActiveMaterials} active SKUs`}
          icon={<DollarSign className="w-5 h-5" />}
          accent="blue"
        />
        <KpiCard
          title="Available Stock"
          value={Number(k.availableStock).toLocaleString()}
          subtitle="Ready for allocation"
          icon={<PackageCheck className="w-5 h-5" />}
          accent="emerald"
        />
        <KpiCard
          title="Reserved Stock"
          value={Number(k.reservedStock).toLocaleString()}
          subtitle="Locked for production"
          icon={<ScrollText className="w-5 h-5" />}
          accent="violet"
        />
        <KpiCard
          title="Fabric Rolls"
          value={k.totalFabricRolls}
          subtitle={`${Number(k.quarantinedStock).toLocaleString()} in QA/Quarantine`}
          icon={<ShieldAlert className="w-5 h-5" />}
          accent="indigo"
        />
        <KpiCard
          title="Pending POs"
          value={k.pendingPurchaseOrders}
          subtitle={`${k.pendingGrns} pending GRNs`}
          icon={<ShoppingCart className="w-5 h-5" />}
          accent="amber"
        />
        <KpiCard
          title="Pending QA"
          value={k.pendingInspections}
          subtitle={`${k.lowStockMaterials} low-stock alerts`}
          icon={<ClipboardCheck className="w-5 h-5" />}
          accent="rose"
        />
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        <div className="lg:col-span-7 flex flex-col bg-white/85 backdrop-blur-xl rounded-2xl border border-slate-200/80 p-6 shadow-[0_6px_24px_-6px_rgba(15,23,42,0.06)]">
          <div className="flex flex-wrap items-center justify-between gap-3 mb-5">
            <div>
              <div className="flex items-center gap-2">
                <TrendingUp className="w-4 h-4 text-blue-600" />
                <h3 className="text-sm font-bold text-slate-900">Monthly Inventory Valuation &amp; Movement Trends</h3>
              </div>
              <p className="text-xs text-slate-500 mt-0.5">Inventory value ($) vs Receipts &amp; Production Issues</p>
            </div>
            <div className="flex items-center gap-3 text-[11px] font-medium text-slate-600">
              <span className="inline-flex items-center gap-1.5">
                <span className="w-2.5 h-2.5 rounded-full bg-blue-600" /> Valuation
              </span>
              <span className="inline-flex items-center gap-1.5">
                <span className="w-2.5 h-2.5 rounded-full bg-emerald-600" /> Received
              </span>
              <span className="inline-flex items-center gap-1.5">
                <span className="w-2.5 h-2.5 rounded-full bg-violet-600" /> Issued
              </span>
            </div>
          </div>
          <div className="h-72 mt-auto">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={data.monthlyTrend}>
                <defs>
                  <linearGradient id="valGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#2563eb" stopOpacity={0.28} />
                    <stop offset="95%" stopColor="#2563eb" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="month" tick={{ fontSize: 12, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fontSize: 12, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Area type="monotone" dataKey="value" name="Valuation ($)" stroke="#2563eb" strokeWidth={2.5} fill="url(#valGrad)" />
                <Area type="monotone" dataKey="received" name="Received" stroke="#059669" strokeWidth={2} fillOpacity={0} />
                <Area type="monotone" dataKey="issued" name="Issued" stroke="#7c3aed" strokeWidth={2} fillOpacity={0} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="lg:col-span-5 flex flex-col bg-white/85 backdrop-blur-xl rounded-2xl border border-slate-200/80 p-6 shadow-[0_6px_24px_-6px_rgba(15,23,42,0.06)]">
          <div className="mb-5">
            <h3 className="text-sm font-bold text-slate-900">Stock Valuation by Material Category</h3>
            <p className="text-xs text-slate-500 mt-0.5">Distribution across fabrics and trims</p>
          </div>
          <div className="h-72 mt-auto">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={data.categoryDistribution}
                  dataKey="value"
                  nameKey="name"
                  cx="50%"
                  cy="46%"
                  innerRadius={56}
                  outerRadius={90}
                  paddingAngle={4}
                >
                  {data.categoryDistribution.map((_: any, i: number) => (
                    <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} stroke="rgba(255,255,255,0.8)" strokeWidth={2} />
                  ))}
                </Pie>
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} formatter={(v: any) => `$${Number(v).toLocaleString()}`} />
                <Legend wrapperStyle={{ fontSize: '11px' }} />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Supplier Performance + Low Stock Alerts */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        <div className="lg:col-span-6 flex flex-col bg-white/85 backdrop-blur-xl rounded-2xl border border-slate-200/80 p-6 shadow-[0_6px_24px_-6px_rgba(15,23,42,0.06)]">
          <div className="mb-5">
            <h3 className="text-sm font-bold text-slate-900">Supplier On-Time Delivery &amp; Quality</h3>
            <p className="text-xs text-slate-500 mt-0.5">On-time delivery % vs defect rate %</p>
          </div>
          <div className="h-64 mt-auto">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.supplierPerformance}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="supplierCode" tick={{ fontSize: 11, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fontSize: 11, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend wrapperStyle={{ fontSize: '11px' }} />
                <Bar dataKey="onTimeDeliveryPct" name="On-Time %" fill="#2563eb" radius={[6, 6, 0, 0]} />
                <Bar dataKey="defectPct" name="Defect %" fill="#e11d48" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="lg:col-span-6 flex flex-col bg-white/85 backdrop-blur-xl rounded-2xl border border-slate-200/80 p-6 shadow-[0_6px_24px_-6px_rgba(15,23,42,0.06)]">
          <div className="flex items-center justify-between gap-3 mb-4">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 rounded-xl bg-amber-500/10 border border-amber-500/20 flex items-center justify-center">
                <AlertTriangle className="w-4 h-4 text-amber-600" />
              </div>
              <div>
                <h3 className="text-sm font-bold text-slate-900">Low-Stock &amp; Reorder Alerts</h3>
                <p className="text-[11px] text-slate-500">Materials approaching safety stock threshold</p>
              </div>
            </div>
            <Link
              to="/requisitions"
              className="inline-flex items-center gap-1 px-3 py-1.5 rounded-xl bg-blue-50 hover:bg-blue-100 text-xs font-semibold text-blue-700 transition-colors shrink-0"
            >
              Create PR <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
          <div className="overflow-x-auto flex-1">
            <table className="w-full text-xs">
              <thead>
                <tr className="border-b border-slate-200/80 text-slate-400 text-left">
                  <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px]">Material</th>
                  <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px]">Warehouse</th>
                  <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px] text-right">Available</th>
                  <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px] text-right">Reorder Pt</th>
                  <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px] text-right">Health</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {lowStock.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="py-10 text-center text-slate-400">
                      All materials are above reorder levels
                    </td>
                  </tr>
                ) : (
                  lowStock.map((row: any, idx: number) => (
                    <tr key={idx} className="hover:bg-slate-50/80 transition-colors">
                      <td className="py-3 font-semibold text-slate-800">{row.materialCode}</td>
                      <td className="py-3 text-slate-500">{row.warehouseCode}</td>
                      <td className="py-3 text-right font-mono font-semibold text-rose-600 tabular-nums">
                        {row.availableQty} {row.uom}
                      </td>
                      <td className="py-3 text-right font-mono text-slate-600 tabular-nums">{row.reorderLevel}</td>
                      <td className="py-3 text-right">
                        <StatusBadge status={Number(row.availableQty) <= Number(row.safetyStock) ? 'CRITICAL' : 'LOW_STOCK'} />
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Recent Transactions */}
      <div className="bg-white/85 backdrop-blur-xl rounded-2xl border border-slate-200/80 p-6 shadow-[0_6px_24px_-6px_rgba(15,23,42,0.06)]">
        <div className="flex items-center justify-between gap-3 mb-4">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-xl bg-blue-500/10 border border-blue-500/20 flex items-center justify-center">
              <Activity className="w-4 h-4 text-blue-600" />
            </div>
            <div>
              <h3 className="text-sm font-bold text-slate-900">Recent Inventory Ledger Transactions</h3>
              <p className="text-[11px] text-slate-500">Immutable stock movement entries across warehouses</p>
            </div>
          </div>
          <Link
            to="/movements"
            className="inline-flex items-center gap-1 px-3 py-1.5 rounded-xl bg-slate-100 hover:bg-slate-200/70 text-xs font-semibold text-slate-700 transition-colors shrink-0"
          >
            View full ledger <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b border-slate-200/80 text-slate-400 text-left">
                <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px]">Reference</th>
                <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px]">Type</th>
                <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px]">Source Doc</th>
                <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px] text-right">Quantity</th>
                <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px] text-right">Balance After</th>
                <th className="py-2.5 font-semibold uppercase tracking-wider text-[10px] text-right">Timestamp</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {data.recentTransactions.map((tx: any) => (
                <tr key={tx.id} className="hover:bg-slate-50/80 transition-colors">
                  <td className="py-3 font-mono font-semibold text-slate-800">{tx.referenceNo}</td>
                  <td className="py-3">
                    <StatusBadge status={tx.transactionType} />
                  </td>
                  <td className="py-3 text-slate-600">{tx.sourceDocNo || tx.sourceDocType || '-'}</td>
                  <td
                    className={`py-3 text-right font-mono font-bold tabular-nums ${
                      Number(tx.quantity) >= 0 ? 'text-emerald-600' : 'text-rose-600'
                    }`}
                  >
                    {Number(tx.quantity) > 0 ? `+${tx.quantity}` : tx.quantity}
                  </td>
                  <td className="py-3 text-right font-mono text-slate-700 tabular-nums">{tx.balanceAfter}</td>
                  <td className="py-3 text-right text-slate-400 tabular-nums">
                    {new Date(tx.createdAt).toLocaleString()}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';

export default function DashboardPage() {
  return null;
}
import React from 'react';
export default function DashboardPage() {
  return null;
}
import React from 'react';
export default function DashboardPage() {
  return null;
}
import React from 'react';
export default function DashboardPage() {
  return null;
}
import React from 'react';
export default function DashboardPage() {
  return null;
}
import React from 'react';
export default function DashboardPage() {
  return null;
}
import React from 'react';
export default function DashboardPage() {
  return null;
}
