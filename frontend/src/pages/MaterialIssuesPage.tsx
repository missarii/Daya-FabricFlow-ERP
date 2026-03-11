import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, FileDown } from 'lucide-react';
import { api, downloadBlob } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { FabricRoll, Material, Warehouse } from '../types/erp';

export const MaterialIssuesPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [err, setErr] = useState('');
  const [form, setForm] = useState({
    productionOrderId: 1, warehouseId: 1, materialId: 1, rollId: 0, reservationId: 0,
    issuedQty: 500, receivedByProd: 'Cutting Floor Supervisor', fromReserved: false
  });

  const { data: issues = [] } = useQuery<any[]>({ queryKey: ['issues'], queryFn: async () => (await api.get('/material-issues')).data.data });
  const { data: orders = [] } = useQuery<any[]>({ queryKey: ['prod-orders'], queryFn: async () => (await api.get('/production-orders')).data.data });
  const { data: reservations = [] } = useQuery<any[]>({ queryKey: ['reservations'], queryFn: async () => (await api.get('/reservations')).data.data });
  const { data: rolls = [] } = useQuery<FabricRoll[]>({ queryKey: ['rolls'], queryFn: async () => (await api.get('/fabric-rolls')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });
  const { data: warehouses = [] } = useQuery<Warehouse[]>({ queryKey: ['warehouses'], queryFn: async () => (await api.get('/warehouses')).data.data });

  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));

  const issueMat = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr('');
    try {
      await api.post('/material-issues', {
        productionOrderId: form.productionOrderId,
        warehouseId: form.warehouseId,
        receivedByProd: form.receivedByProd,
        lines: [{
          materialId: form.materialId,
          rollId: form.rollId || null,
          reservationId: form.reservationId || null,
          issuedQty: form.issuedQty,
          fromReserved: form.fromReserved || form.reservationId > 0
        }]
      });
      setOpen(false);
      qc.invalidateQueries({ queryKey: ['issues'] });
      qc.invalidateQueries({ queryKey: ['balances'] });
      qc.invalidateQueries({ queryKey: ['rolls'] });
      qc.invalidateQueries({ queryKey: ['reservations'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Issue failed');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Production Material Issuing"
        subtitle="Pick QA-accepted or reserved fabric rolls, issue to cutting floor & generate Issue Notes"
        actions={<button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5"><Plus className="w-4 h-4" /> Issue Material</button>}
      />

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Issue #</th><th className="py-2.5">Production Order</th><th className="py-2.5">Issued Lines</th>
              <th className="py-2.5">Received By</th><th className="py-2.5">Status</th><th className="py-2.5 text-right">Issue Note PDF</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {issues.length === 0 ? <tr><td colSpan={6} className="py-8 text-center text-slate-400">No material issues recorded yet</td></tr> : issues.map((iss) => (
              <tr key={iss.id}>
                <td className="py-3 font-mono font-bold text-blue-700">{iss.issueNumber}</td>
                <td className="py-3 font-mono">PROD #{iss.productionOrderId}</td>
                <td className="py-3">{iss.lines?.map((l: any) => <div key={l.id}>{matMap[l.materialId] || l.materialId}: <b>{l.issuedQty} {l.uom}</b> {l.rollId ? `(Roll #${l.rollId})` : ''}</div>)}</td>
                <td className="py-3">{iss.receivedByProd}</td>
                <td className="py-3"><StatusBadge status={iss.status} /></td>
                <td className="py-3 text-right">
                  <button onClick={() => downloadBlob(`/material-issues/${iss.id}/pdf`, `${iss.issueNumber}.pdf`)} className="px-2.5 py-1 rounded-lg bg-slate-100 text-slate-800 font-semibold inline-flex items-center gap-1">
                    <FileDown className="w-3.5 h-3.5" /> Issue Note PDF
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={issueMat} className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Issue Material to Production</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl">{err}</div>}
            <select value={form.productionOrderId} onChange={(e) => setForm({ ...form, productionOrderId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {orders.map((o) => <option key={o.id} value={o.id}>{o.orderNumber} — {o.productName}</option>)}
            </select>
            <select value={form.warehouseId} onChange={(e) => setForm({ ...form, warehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseName}</option>)}
            </select>
            <select value={form.reservationId} onChange={(e) => {
              const res = reservations.find((r) => r.id === Number(e.target.value));
              if (res) setForm({ ...form, reservationId: res.id, materialId: res.materialId, rollId: res.rollId || 0, issuedQty: res.reservedQty - res.issuedQty, fromReserved: true });
              else setForm({ ...form, reservationId: 0, fromReserved: false });
            }} className="w-full border rounded-xl px-3 py-2">
              <option value={0}>-- Direct Available Issue (or select Reservation) --</option>
              {reservations.filter((r) => r.status === 'ACTIVE').map((r) => (
                <option key={r.id} value={r.id}>{r.reservationNo} ({matMap[r.materialId]} • {r.reservedQty - r.issuedQty})</option>
              ))}
            </select>
            <select value={form.materialId} onChange={(e) => setForm({ ...form, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <select value={form.rollId} onChange={(e) => setForm({ ...form, rollId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              <option value={0}>-- No Specific Roll (Bulk) --</option>
              {rolls.filter((r) => ['ACCEPTED', 'CONDITIONAL_ACCEPTANCE'].includes(r.qualityStatus)).map((r) => (
                <option key={r.id} value={r.id}>{r.rollCode} (Shade {r.shadeCode} • {r.currentLength} {r.uom})</option>
              ))}
            </select>
            <input type="number" required placeholder="Issued Qty" value={form.issuedQty} onChange={(e) => setForm({ ...form, issuedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <input required placeholder="Received By (Production Floor)" value={form.receivedByProd} onChange={(e) => setForm({ ...form, receivedByProd: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <div className="flex justify-end gap-2 pt-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Issue Material</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
