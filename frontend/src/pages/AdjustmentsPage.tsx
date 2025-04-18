import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, CheckCircle2, ClipboardList } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material, Warehouse } from '../types/erp';

export const AdjustmentsPage: React.FC = () => {
  const qc = useQueryClient();
  const [adjOpen, setAdjOpen] = useState(false);
  const [cntOpen, setCntOpen] = useState(false);
  const [adjForm, setAdjForm] = useState({ warehouseId: 1, materialId: 1, adjustmentType: 'INCREASE', quantityDelta: 50, reason: 'Physical count reconciliation' });
  const [cntForm, setCntForm] = useState({ warehouseId: 1, materialId: 1, countedQty: 4500, notes: 'Scheduled monthly cycle count' });

  const { data: adjustments = [] } = useQuery<any[]>({ queryKey: ['adjustments'], queryFn: async () => (await api.get('/inventory/adjustments')).data.data });
  const { data: counts = [] } = useQuery<any[]>({ queryKey: ['counts'], queryFn: async () => (await api.get('/inventory/cycle-counts')).data.data });
  const { data: warehouses = [] } = useQuery<Warehouse[]>({ queryKey: ['warehouses'], queryFn: async () => (await api.get('/warehouses')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });

  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));

  const createAdj = async (e: React.FormEvent) => {
    e.preventDefault();
    const delta = adjForm.adjustmentType === 'DECREASE' ? -Math.abs(adjForm.quantityDelta) : Math.abs(adjForm.quantityDelta);
    await api.post('/inventory/adjustments', { ...adjForm, quantityDelta: delta });
    setAdjOpen(false);
    qc.invalidateQueries({ queryKey: ['adjustments'] });
  };

  const createCount = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/inventory/cycle-counts', {
      warehouseId: cntForm.warehouseId,
      notes: cntForm.notes,
      lines: [{ materialId: cntForm.materialId, countedQty: cntForm.countedQty }]
    });
    setCntOpen(false);
    qc.invalidateQueries({ queryKey: ['counts'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Stock Adjustments & Cycle Counts"
        subtitle="Authorized inventory adjustments and physical stock verification reconciliation"
        actions={
          <>
            <button onClick={() => setCntOpen(true)} className="px-3.5 py-2 rounded-xl bg-white border text-xs font-semibold flex items-center gap-1.5">
              <ClipboardList className="w-4 h-4 text-indigo-600" /> Record Cycle Count
            </button>
            <button onClick={() => setAdjOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5">
              <Plus className="w-4 h-4" /> Request Adjustment
            </button>
          </>
        }
      />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border p-5 shadow-sm">
          <h3 className="text-sm font-bold mb-3">Stock Adjustment Requests</h3>
          <table className="w-full text-xs">
            <thead><tr className="border-b text-slate-400 text-left"><th className="py-2">Number</th><th className="py-2">Material</th><th className="py-2">Type</th><th className="py-2 text-right">Delta</th><th className="py-2">Status</th><th className="py-2 text-right">Action</th></tr></thead>
            <tbody className="divide-y">
              {adjustments.length === 0 ? <tr><td colSpan={6} className="py-6 text-center text-slate-400">No adjustment requests</td></tr> : adjustments.map((a) => (
                <tr key={a.id}>
                  <td className="py-2.5 font-mono font-bold">{a.adjustmentNumber}</td>
                  <td className="py-2.5">{matMap[a.materialId] || a.materialId}</td>
                  <td className="py-2.5">{a.adjustmentType}</td>
                  <td className="py-2.5 text-right font-mono font-bold">{a.quantityDelta}</td>
                  <td className="py-2.5"><StatusBadge status={a.status} /></td>
                  <td className="py-2.5 text-right">
                    {a.status === 'PENDING_APPROVAL' && (
                      <button onClick={async () => { await api.post(`/inventory/adjustments/${a.id}/approve`); qc.invalidateQueries({ queryKey: ['adjustments'] }); }} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-semibold inline-flex items-center gap-1">
                        <CheckCircle2 className="w-3.5 h-3.5" /> Approve
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="bg-white rounded-2xl border p-5 shadow-sm">
          <h3 className="text-sm font-bold mb-3">Physical Cycle Counts</h3>
          <table className="w-full text-xs">
            <thead><tr className="border-b text-slate-400 text-left"><th className="py-2">Count #</th><th className="py-2">Date</th><th className="py-2">Variance Summary</th><th className="py-2">Status</th></tr></thead>
            <tbody className="divide-y">
              {counts.length === 0 ? <tr><td colSpan={4} className="py-6 text-center text-slate-400">No cycle counts recorded</td></tr> : counts.map((c) => (
                <tr key={c.id}>
                  <td className="py-2.5 font-mono font-bold">{c.countNumber}</td>
                  <td className="py-2.5">{c.countDate}</td>
                  <td className="py-2.5">{c.lines?.map((l: any) => <div key={l.id}>{matMap[l.materialId]}: Sys {l.systemQty} vs Count {l.countedQty} (Var: <b>{l.varianceQty}</b>)</div>)}</td>
                  <td className="py-2.5"><StatusBadge status={c.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {adjOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createAdj} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Request Inventory Adjustment</h3>
            <select value={adjForm.warehouseId} onChange={(e) => setAdjForm({ ...adjForm, warehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseName}</option>)}
            </select>
            <select value={adjForm.materialId} onChange={(e) => setAdjForm({ ...adjForm, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <select value={adjForm.adjustmentType} onChange={(e) => setAdjForm({ ...adjForm, adjustmentType: e.target.value })} className="w-full border rounded-xl px-3 py-2">
              <option value="INCREASE">INCREASE (+)</option>
              <option value="DECREASE">DECREASE (-)</option>
              <option value="DAMAGE">MARK DAMAGED</option>
            </select>
            <input type="number" required placeholder="Quantity" value={adjForm.quantityDelta} onChange={(e) => setAdjForm({ ...adjForm, quantityDelta: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <input required placeholder="Reason for adjustment" value={adjForm.reason} onChange={(e) => setAdjForm({ ...adjForm, reason: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setAdjOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Submit</button>
            </div>
          </form>
        </div>
      )}

      {cntOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createCount} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Record Physical Cycle Count</h3>
            <select value={cntForm.warehouseId} onChange={(e) => setCntForm({ ...cntForm, warehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseName}</option>)}
            </select>
            <select value={cntForm.materialId} onChange={(e) => setCntForm({ ...cntForm, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <input type="number" required placeholder="Counted Physical Qty" value={cntForm.countedQty} onChange={(e) => setCntForm({ ...cntForm, countedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <input placeholder="Notes" value={cntForm.notes} onChange={(e) => setCntForm({ ...cntForm, notes: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setCntOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-indigo-600 text-white font-semibold">Save Count</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
import React from 'react';
export default function AdjustmentsPage() {
  return null;
}
import React from 'react';
export default function AdjustmentsPage() {
  return null;
}
import React from 'react';
export default function AdjustmentsPage() {
  return null;
}
import React from 'react';
export default function AdjustmentsPage() {
  return null;
}
import React from 'react';
export default function AdjustmentsPage() {
  return null;
}
