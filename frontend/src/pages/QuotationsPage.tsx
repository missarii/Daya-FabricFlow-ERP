import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material, Supplier } from '../types/erp';

export const QuotationsPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ supplierId: 1, materialId: 1, quotedPrice: 2.45, leadTimeDays: 10, validUntil: '2026-12-31' });

  const { data: quotations = [] } = useQuery<any[]>({ queryKey: ['quotations'], queryFn: async () => (await api.get('/quotations')).data.data });
  const { data: suppliers = [] } = useQuery<Supplier[]>({ queryKey: ['suppliers'], queryFn: async () => (await api.get('/suppliers')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });

  const supMap = Object.fromEntries(suppliers.map((s) => [s.id, s.companyName]));
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialName]));

  const create = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/quotations', form);
    setOpen(false);
    qc.invalidateQueries({ queryKey: ['quotations'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Supplier Quotations"
        subtitle="Compare supplier unit prices, lead times, and quotation validity"
        actions={<button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5"><Plus className="w-4 h-4" /> Record Quotation</button>}
      />
      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Quotation #</th><th className="py-2.5">Supplier</th><th className="py-2.5">Material</th>
              <th className="py-2.5 text-right">Quoted Price</th><th className="py-2.5">Lead Time</th><th className="py-2.5">Valid Until</th><th className="py-2.5">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {quotations.length === 0 ? (
              <tr><td colSpan={7} className="py-6 text-center text-slate-400">No supplier quotations recorded yet</td></tr>
            ) : quotations.map((q) => (
              <tr key={q.id}>
                <td className="py-2.5 font-mono font-bold">{q.quotationNo}</td>
                <td className="py-2.5 font-semibold">{supMap[q.supplierId] || q.supplierId}</td>
                <td className="py-2.5">{matMap[q.materialId] || q.materialId}</td>
                <td className="py-2.5 text-right font-mono font-bold">${q.quotedPrice} {q.currency}</td>
                <td className="py-2.5">{q.leadTimeDays} days</td>
                <td className="py-2.5">{q.validUntil}</td>
                <td className="py-2.5"><StatusBadge status={q.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={create} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Record Supplier Quotation</h3>
            <select value={form.supplierId} onChange={(e) => setForm({ ...form, supplierId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {suppliers.map((s) => <option key={s.id} value={s.id}>{s.companyName}</option>)}
            </select>
            <select value={form.materialId} onChange={(e) => setForm({ ...form, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <input type="number" step="0.01" placeholder="Quoted Price" value={form.quotedPrice} onChange={(e) => setForm({ ...form, quotedPrice: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <input type="number" placeholder="Lead Time (Days)" value={form.leadTimeDays} onChange={(e) => setForm({ ...form, leadTimeDays: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <input type="date" value={form.validUntil} onChange={(e) => setForm({ ...form, validUntil: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <div className="flex justify-end gap-2 pt-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Save</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
