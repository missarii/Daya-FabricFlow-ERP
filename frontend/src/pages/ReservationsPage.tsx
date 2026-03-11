import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { BookmarkPlus, Sparkles, Unlock } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { FabricRoll, Material, Warehouse } from '../types/erp';

export const ReservationsPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [err, setErr] = useState('');
  const [recommended, setRecommended] = useState<FabricRoll[]>([]);
  const [form, setForm] = useState({ productionOrderId: 1, materialId: 1, warehouseId: 1, requiredQty: 1500, preferredShade: 'NVY-A1', priority: 'HIGH' });

  const { data: reservations = [] } = useQuery<any[]>({ queryKey: ['reservations'], queryFn: async () => (await api.get('/reservations')).data.data });
  const { data: prodOrders = [] } = useQuery<any[]>({ queryKey: ['prod-orders'], queryFn: async () => (await api.get('/production-orders')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });
  const { data: warehouses = [] } = useQuery<Warehouse[]>({ queryKey: ['warehouses'], queryFn: async () => (await api.get('/warehouses')).data.data });

  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));

  const previewRolls = async () => {
    setErr('');
    try {
      const res = await api.get(`/reservations/recommend?materialId=${form.materialId}&warehouseId=${form.warehouseId}&requiredQty=${form.requiredQty}&preferredShade=${encodeURIComponent(form.preferredShade)}`);
      setRecommended(res.data.data);
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Could not compute recommendation');
    }
  };

  const reserve = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr('');
    try {
      await api.post('/reservations', form);
      setOpen(false);
      qc.invalidateQueries({ queryKey: ['reservations'] });
      qc.invalidateQueries({ queryKey: ['balances'] });
      qc.invalidateQueries({ queryKey: ['rolls'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Reservation failed');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Shade-Aware Stock Reservations"
        subtitle="Intelligent fabric roll allocation preventing mixed dye shades and over-reservation"
        actions={
          <button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5">
            <BookmarkPlus className="w-4 h-4" /> Reserve Materials
          </button>
        }
      />

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Reservation #</th><th className="py-2.5">Production Order</th><th className="py-2.5">Material</th>
              <th className="py-2.5">Roll / Shade</th><th className="py-2.5 text-right">Reserved / Issued</th>
              <th className="py-2.5">Priority</th><th className="py-2.5">Status</th><th className="py-2.5 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {reservations.map((r) => (
              <tr key={r.id}>
                <td className="py-3 font-mono font-bold text-slate-900">{r.reservationNo}</td>
                <td className="py-3 font-mono">PROD #{r.productionOrderId}</td>
                <td className="py-3 font-semibold">{matMap[r.materialId] || r.materialId}</td>
                <td className="py-3">{r.rollId ? `Roll #${r.rollId}` : 'Bulk'} • <span className="font-semibold text-indigo-700">{r.shadeCode || '-'}</span></td>
                <td className="py-3 text-right font-mono">{r.reservedQty} / {r.issuedQty}</td>
                <td className="py-3"><StatusBadge status={r.priority} /></td>
                <td className="py-3"><StatusBadge status={r.status} /></td>
                <td className="py-3 text-right">
                  {r.status === 'ACTIVE' && (
                    <button onClick={async () => { await api.post(`/reservations/${r.id}/release`); qc.invalidateQueries({ queryKey: ['reservations'] }); }} className="px-2.5 py-1 rounded-lg bg-amber-50 text-amber-700 font-semibold inline-flex items-center gap-1">
                      <Unlock className="w-3.5 h-3.5" /> Release
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={reserve} className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-xl text-xs">
            <h3 className="text-lg font-bold">Intelligent Shade-Aware Material Reservation</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl">{err}</div>}
            <div className="grid grid-cols-2 gap-3">
              <div><label className="block font-semibold mb-1">Production Order</label>
                <select value={form.productionOrderId} onChange={(e) => setForm({ ...form, productionOrderId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
                  {prodOrders.map((p) => <option key={p.id} value={p.id}>{p.orderNumber} — {p.productName}</option>)}
                </select>
              </div>
              <div><label className="block font-semibold mb-1">Warehouse</label>
                <select value={form.warehouseId} onChange={(e) => setForm({ ...form, warehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
                  {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseName}</option>)}
                </select>
              </div>
              <div><label className="block font-semibold mb-1">Material</label>
                <select value={form.materialId} onChange={(e) => setForm({ ...form, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
                  {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
                </select>
              </div>
              <div><label className="block font-semibold mb-1">Required Quantity</label>
                <input type="number" required value={form.requiredQty} onChange={(e) => setForm({ ...form, requiredQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
              </div>
              <div><label className="block font-semibold mb-1">Preferred Shade (optional)</label>
                <input value={form.preferredShade} onChange={(e) => setForm({ ...form, preferredShade: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
              </div>
              <div className="flex items-end">
                <button type="button" onClick={previewRolls} className="w-full py-2 rounded-xl bg-indigo-50 text-indigo-700 font-semibold flex items-center justify-center gap-1">
                  <Sparkles className="w-3.5 h-3.5" /> Preview Roll Match
                </button>
              </div>
            </div>
            {recommended.length > 0 && (
              <div className="p-3 bg-slate-50 rounded-xl max-h-36 overflow-y-auto space-y-1">
                <div className="font-bold text-slate-700">Recommended Compatible Rolls ({recommended.length}):</div>
                {recommended.map((r) => (
                  <div key={r.id} className="flex justify-between font-mono text-[11px]">
                    <span>{r.rollCode} (Shade {r.shadeCode})</span>
                    <span>{r.currentLength - r.reservedLength} {r.uom}</span>
                  </div>
                ))}
              </div>
            )}
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Confirm Reservation</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
