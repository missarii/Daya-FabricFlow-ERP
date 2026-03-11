import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { FileSpreadsheet, FileDown } from 'lucide-react';
import { api, downloadBlob } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';

export const ReportsPage: React.FC = () => {
  const [tab, setTab] = useState<'inventory' | 'purchasing' | 'suppliers' | 'quality'>('inventory');

  const { data: inv = [] } = useQuery<any[]>({ queryKey: ['rep-inv'], queryFn: async () => (await api.get('/reports/inventory')).data.data });
  const { data: pur = [] } = useQuery<any[]>({ queryKey: ['rep-pur'], queryFn: async () => (await api.get('/reports/purchasing')).data.data });
  const { data: sup = [] } = useQuery<any[]>({ queryKey: ['rep-sup'], queryFn: async () => (await api.get('/reports/suppliers')).data.data });
  const { data: qual } = useQuery<any>({ queryKey: ['rep-qual'], queryFn: async () => (await api.get('/reports/quality')).data.data });

  return (
    <div className="space-y-6">
      <PageHeader
        title="Enterprise Reports & Analytics"
        subtitle="Real-time valuation, procurement fulfillment, supplier scorecards & quality summaries with Excel/PDF exports"
        actions={
          <>
            <button onClick={() => downloadBlob(`/reports/export/excel?type=${tab === 'purchasing' ? 'purchasing' : 'inventory'}`, `daya-${tab}.xlsx`)} className="px-3.5 py-2 rounded-xl bg-emerald-600 text-white text-xs font-semibold flex items-center gap-1.5">
              <FileSpreadsheet className="w-4 h-4" /> Export Excel (.xlsx)
            </button>
            <button onClick={() => downloadBlob(`/reports/export/pdf?type=${tab === 'purchasing' ? 'purchasing' : 'inventory'}`, `daya-${tab}.pdf`)} className="px-3.5 py-2 rounded-xl bg-slate-900 text-white text-xs font-semibold flex items-center gap-1.5">
              <FileDown className="w-4 h-4" /> Export PDF
            </button>
          </>
        }
      />

      <div className="flex flex-wrap gap-2">
        {[
          ['inventory', 'Inventory Valuation'],
          ['purchasing', 'Purchasing Report'],
          ['suppliers', 'Supplier Performance'],
          ['quality', 'Quality & NCR Summary']
        ].map(([k, label]) => (
          <button
            key={k}
            onClick={() => setTab(k as any)}
            className={`px-4 py-2 rounded-xl text-xs font-semibold border transition-colors ${tab === k ? 'bg-blue-600 text-white border-blue-600' : 'bg-white text-slate-600 hover:bg-slate-50'}`}
          >
            {label}
          </button>
        ))}
      </div>

      <div className="bg-white rounded-2xl border p-5 shadow-sm overflow-x-auto">
        {tab === 'inventory' && (
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b text-slate-400 text-left">
                <th className="py-2">Code</th><th className="py-2">Material</th><th className="py-2">Warehouse</th>
                <th className="py-2 text-right">Physical</th><th className="py-2 text-right">Available</th>
                <th className="py-2 text-right">Reserved</th><th className="py-2 text-right">Unit Cost</th><th className="py-2 text-right">Total Value ($)</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {inv.map((r, i) => (
                <tr key={i}>
                  <td className="py-2.5 font-mono font-bold">{r.materialCode}</td>
                  <td className="py-2.5">{r.materialName}</td>
                  <td className="py-2.5">{r.warehouse}</td>
                  <td className="py-2.5 text-right font-mono">{r.physicalQty}</td>
                  <td className="py-2.5 text-right font-mono text-emerald-700 font-semibold">{r.availableQty}</td>
                  <td className="py-2.5 text-right font-mono">{r.reservedQty}</td>
                  <td className="py-2.5 text-right font-mono">${r.avgUnitCost}</td>
                  <td className="py-2.5 text-right font-mono font-bold">${Number(r.valuation).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {tab === 'purchasing' && (
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b text-slate-400 text-left">
                <th className="py-2">PO Number</th><th className="py-2">Supplier</th><th className="py-2">Order Date</th>
                <th className="py-2">Expected</th><th className="py-2 text-right">Total Amount</th><th className="py-2">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {pur.map((p, i) => (
                <tr key={i}>
                  <td className="py-2.5 font-mono font-bold text-blue-700">{p.poNumber}</td>
                  <td className="py-2.5 font-semibold">{p.supplier}</td>
                  <td className="py-2.5">{p.orderDate}</td>
                  <td className="py-2.5">{p.expectedDate}</td>
                  <td className="py-2.5 text-right font-mono font-bold">{p.currency} {Number(p.totalAmount).toLocaleString()}</td>
                  <td className="py-2.5"><StatusBadge status={p.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {tab === 'suppliers' && (
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b text-slate-400 text-left">
                <th className="py-2">Code</th><th className="py-2">Supplier</th><th className="py-2">Country</th>
                <th className="py-2 text-right">On-Time %</th><th className="py-2 text-right">Defect %</th>
                <th className="py-2 text-right">Orders</th><th className="py-2 text-right">Spend ($)</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {sup.map((s) => (
                <tr key={s.supplierId}>
                  <td className="py-2.5 font-mono font-bold">{s.supplierCode}</td>
                  <td className="py-2.5 font-semibold">{s.companyName}</td>
                  <td className="py-2.5">{s.country}</td>
                  <td className="py-2.5 text-right font-mono text-emerald-600 font-bold">{s.onTimeDeliveryPct}%</td>
                  <td className="py-2.5 text-right font-mono text-rose-600">{s.defectPct}%</td>
                  <td className="py-2.5 text-right font-mono">{s.totalOrders}</td>
                  <td className="py-2.5 text-right font-mono font-bold">${Number(s.totalPurchaseVolume).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {tab === 'quality' && qual && (
          <div className="space-y-4">
            <div className="grid grid-cols-2 sm:grid-cols-5 gap-3 text-xs">
              {Object.entries(qual.summary).map(([k, v]) => (
                <div key={k} className="p-3 rounded-xl bg-slate-50 border">
                  <div className="text-slate-400 uppercase font-semibold">{k}</div>
                  <div className="text-xl font-extrabold text-slate-900 mt-1">{String(v)}</div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
