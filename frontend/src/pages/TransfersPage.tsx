import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, CheckCircle, Truck, PackageCheck } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material, Warehouse } from '../types/erp';

export const TransfersPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [err, setErr] = useState('');
  const [form, setForm] = useState({ fromWarehouseId: 1, toWarehouseId: 2, materialId: 1, requestedQty: 500, notes: '' });

  const { data: transfers = [] } = useQuery<any[]>({ queryKey: ['transfers'], queryFn: async () => (await api.get('/inventory/transfers')).data.data });
  const { data: warehouses = [] } = useQuery<Warehouse[]>({ queryKey: ['warehouses'], queryFn: async () => (await api.get('/warehouses')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });

  const whMap = Object.fromEntries(warehouses.map((w) => [w.id, w.warehouseCode]));
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));

  const createTransfer = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr('');
    try {
      await api.post('/inventory/transfers', {
        fromWarehouseId: form.fromWarehouseId,
        toWarehouseId: form.toWarehouseId,
        notes: form.notes,
        lines: [{ materialId: form.materialId, requestedQty: form.requestedQty, uom: 'M' }]
      });
      setOpen(false);
      qc.invalidateQueries({ queryKey: ['transfers'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Error creating transfer');
    }
  };

  const act = async (id: number, action: string) => {
    await api.post(`/inventory/transfers/${id}/${action}`);
    qc.invalidateQueries({ queryKey: ['transfers'] });
    qc.invalidateQueries({ queryKey: ['balances'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Inter-Warehouse Stock Transfers"
        subtitle="Controlled multi-stage movement tracking: Requested → Approved → In-Transit → Received"
        actions={<button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5"><Plus className="w-4 h-4" /> New Transfer</button>}
      />

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Transfer #</th><th className="py-2.5">Route</th><th className="py-2.5">Items</th>
              <th className="py-2.5">Status</th><th className="py-2.5 text-right">Workflow Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {transfers.length === 0 ? (
              <tr><td colSpan={5} className="py-8 text-center text-slate-400">No inter-warehouse transfers yet</td></tr>
            ) : transfers.map((t) => (
              <tr key={t.id}>
                <td className="py-3 font-mono font-bold text-slate-900">{t.transferNumber}</td>
                <td className="py-3 font-semibold">{whMap[t.fromWarehouseId] || t.fromWarehouseId} → {whMap[t.toWarehouseId] || t.toWarehouseId}</td>
                <td className="py-3">{t.lines?.map((l: any) => <div key={l.id}>{matMap[l.materialId] || l.materialId}: {l.requestedQty} {l.uom}</div>)}</td>
                <td className="py-3"><StatusBadge status={t.status} /></td>
                <td className="py-3 text-right space-x-1.5">
                  {t.status === 'REQUESTED' && <button onClick={() => act(t.id, 'approve')} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-semibold inline-flex items-center gap-1"><CheckCircle className="w-3.5 h-3.5" /> Approve</button>}
                  {t.status === 'APPROVED' && <button onClick={() => act(t.id, 'dispatch')} className="px-2.5 py-1 rounded-lg bg-sky-50 text-sky-700 font-semibold inline-flex items-center gap-1"><Truck className="w-3.5 h-3.5" /> Dispatch</button>}
                  {t.status === 'IN_TRANSIT' && <button onClick={() => act(t.id, 'receive')} className="px-2.5 py-1 rounded-lg bg-blue-600 text-white font-semibold inline-flex items-center gap-1"><PackageCheck className="w-3.5 h-3.5" /> Receive</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createTransfer} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Request Inter-Warehouse Stock Transfer</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl">{err}</div>}
            <div className="grid grid-cols-2 gap-2">
              <div><label className="block font-semibold mb-1">From Warehouse</label>
                <select value={form.fromWarehouseId} onChange={(e) => setForm({ ...form, fromWarehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
                  {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseCode}</option>)}
                </select>
              </div>
              <div><label className="block font-semibold mb-1">To Warehouse</label>
                <select value={form.toWarehouseId} onChange={(e) => setForm({ ...form, toWarehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
                  {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseCode}</option>)}
                </select>
              </div>
            </div>
            <select value={form.materialId} onChange={(e) => setForm({ ...form, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <input type="number" required placeholder="Quantity" value={form.requestedQty} onChange={(e) => setForm({ ...form, requestedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <input placeholder="Notes" value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <div className="flex justify-end gap-2 pt-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Submit Transfer</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
