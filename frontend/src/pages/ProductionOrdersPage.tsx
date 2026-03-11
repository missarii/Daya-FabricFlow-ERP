import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Factory } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material } from '../types/erp';

export const ProductionOrdersPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({
    styleCode: 'ST-SH-2040', productName: 'Export Dress Shirts', customerName: 'EuroStyle Retail',
    targetQty: 5000, priority: 'HIGH', materialId: 1, requiredQty: 2500, preferredShade: 'NVY-A1'
  });

  const { data: orders = [] } = useQuery<any[]>({ queryKey: ['prod-orders'], queryFn: async () => (await api.get('/production-orders')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));

  const create = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/production-orders', {
      styleCode: form.styleCode, productName: form.productName, customerName: form.customerName,
      targetQty: form.targetQty, priority: form.priority,
      requirements: [{ materialId: form.materialId, requiredQty: form.requiredQty, preferredShade: form.preferredShade }]
    });
    setOpen(false);
    qc.invalidateQueries({ queryKey: ['prod-orders'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Production Orders & Material Requirements"
        subtitle="Manage garment manufacturing orders and bill-of-materials tracking (Required / Reserved / Issued / Consumed / Wastage)"
        actions={<button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5"><Plus className="w-4 h-4" /> New Production Order</button>}
      />

      <div className="space-y-4">
        {orders.map((po) => (
          <div key={po.id} className="bg-white rounded-2xl border p-5 shadow-sm">
            <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center"><Factory className="w-5 h-5" /></div>
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-mono font-bold text-sm text-slate-900">{po.orderNumber}</span>
                    <StatusBadge status={po.status} />
                    <StatusBadge status={po.priority} />
                  </div>
                  <div className="text-xs text-slate-500">{po.productName} • Style: {po.styleCode} • Customer: {po.customerName} • Target: {po.targetQty.toLocaleString()} pcs</div>
                </div>
              </div>
              <div className="text-xs text-slate-500">Due: <b>{po.dueDate}</b></div>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-xs">
                <thead>
                  <tr className="border-b text-slate-400 text-left">
                    <th className="py-2">Material</th><th className="py-2">Shade</th>
                    <th className="py-2 text-right">Required</th><th className="py-2 text-right">Reserved</th>
                    <th className="py-2 text-right">Issued</th><th className="py-2 text-right">Consumed</th>
                    <th className="py-2 text-right">Returned</th><th className="py-2 text-right">Wastage</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {po.requirements?.map((r: any) => (
                    <tr key={r.id}>
                      <td className="py-2 font-mono font-bold text-blue-700">{matMap[r.materialId] || r.materialId}</td>
                      <td className="py-2">{r.preferredShade || '-'}</td>
                      <td className="py-2 text-right font-mono">{r.requiredQty} {r.uom}</td>
                      <td className="py-2 text-right font-mono text-violet-700">{r.reservedQty}</td>
                      <td className="py-2 text-right font-mono text-blue-700">{r.issuedQty}</td>
                      <td className="py-2 text-right font-mono text-emerald-700">{r.consumedQty}</td>
                      <td className="py-2 text-right font-mono">{r.returnedQty}</td>
                      <td className="py-2 text-right font-mono text-rose-600">{r.wastageQty}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        ))}
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={create} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Create Production Order</h3>
            <input required placeholder="Style Code" value={form.styleCode} onChange={(e) => setForm({ ...form, styleCode: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <input required placeholder="Product Name" value={form.productName} onChange={(e) => setForm({ ...form, productName: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <input placeholder="Customer Name" value={form.customerName} onChange={(e) => setForm({ ...form, customerName: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <input type="number" required placeholder="Target Garment Qty" value={form.targetQty} onChange={(e) => setForm({ ...form, targetQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <select value={form.materialId} onChange={(e) => setForm({ ...form, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <div className="grid grid-cols-2 gap-2">
              <input type="number" required placeholder="Required Material Qty" value={form.requiredQty} onChange={(e) => setForm({ ...form, requiredQty: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Preferred Shade" value={form.preferredShade} onChange={(e) => setForm({ ...form, preferredShade: e.target.value })} className="border rounded-xl px-3 py-2" />
            </div>
            <div className="flex justify-end gap-2 pt-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Create Order</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
