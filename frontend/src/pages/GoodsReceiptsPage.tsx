import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, FileDown, CheckCircle2 } from 'lucide-react';
import { api, downloadBlob } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material } from '../types/erp';

export const GoodsReceiptsPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [err, setErr] = useState('');
  const [selectedPoId, setSelectedPoId] = useState<number | ''>('');
  const [form, setForm] = useState({
    deliveryNoteNo: 'DN-2026-881', invoiceNo: 'INV-2026-441', vehicleNo: 'WP-LH-4512',
    receivedQty: 5000, rollCount: 10, shadeCode: 'NVY-A1', poLineId: 0
  });

  const { data: grns = [] } = useQuery<any[]>({ queryKey: ['grns'], queryFn: async () => (await api.get('/goods-receipts')).data.data });
  const { data: pos = [] } = useQuery<any[]>({ queryKey: ['pos'], queryFn: async () => (await api.get('/purchase-orders')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });

  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));
  const receivablePos = pos.filter((p) => ['APPROVED', 'CONFIRMED', 'PARTIALLY_RECEIVED'].includes(p.status));
  const activePo = receivablePos.find((p) => p.id === Number(selectedPoId)) || receivablePos[0];

  const createGrn = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!activePo) return;
    setErr('');
    try {
      const lineId = form.poLineId || activePo.lines[0]?.id;
      await api.post('/goods-receipts', {
        poId: activePo.id,
        warehouseId: activePo.deliveryWarehouseId,
        deliveryNoteNo: form.deliveryNoteNo,
        invoiceNo: form.invoiceNo,
        vehicleNo: form.vehicleNo,
        autoConfirm: true,
        lines: [{
          poLineId: lineId,
          receivedQty: form.receivedQty,
          rollCount: form.rollCount,
          shadeCode: form.shadeCode
        }]
      });
      setOpen(false);
      qc.invalidateQueries({ queryKey: ['grns'] });
      qc.invalidateQueries({ queryKey: ['pos'] });
      qc.invalidateQueries({ queryKey: ['inspections'] });
      qc.invalidateQueries({ queryKey: ['rolls'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'GRN receiving failed');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Goods Receiving & GRN"
        subtitle="Record supplier deliveries, auto-generate fabric roll barcodes, and route goods to Quality Inspection"
        actions={
          <button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5 shadow-sm">
            <Plus className="w-4 h-4" /> Receive Goods (GRN)
          </button>
        }
      />

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">GRN Number</th><th className="py-2.5">Delivery Note / Vehicle</th>
              <th className="py-2.5">Lines &amp; Rolls</th><th className="py-2.5">Received Date</th>
              <th className="py-2.5">QA Gate Status</th><th className="py-2.5 text-right">Barcode Labels</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {grns.length === 0 ? (
              <tr><td colSpan={6} className="py-8 text-center text-slate-400">No GRNs recorded yet. Click "Receive Goods (GRN)" to receive PO-2026-00001!</td></tr>
            ) : grns.map((g) => (
              <tr key={g.id} className="hover:bg-slate-50">
                <td className="py-3 font-mono font-bold text-blue-700">{g.grnNumber}</td>
                <td className="py-3 text-slate-600">{g.deliveryNoteNo || '-'} • {g.vehicleNo || '-'}</td>
                <td className="py-3">
                  {g.lines?.map((l: any) => (
                    <div key={l.id}>{matMap[l.materialId] || l.materialId}: <b>{l.receivedQty} {l.uom}</b> ({l.rollCount} rolls • {l.shadeCode})</div>
                  ))}
                </td>
                <td className="py-3 text-slate-500">{new Date(g.receivedDate).toLocaleString()}</td>
                <td className="py-3"><StatusBadge status={g.status} /></td>
                <td className="py-3 text-right space-x-2">
                  {g.status === 'DRAFT' && (
                    <button onClick={async () => { await api.post(`/goods-receipts/${g.id}/confirm`); qc.invalidateQueries({ queryKey: ['grns'] }); }} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-semibold inline-flex items-center gap-1">
                      <CheckCircle2 className="w-3.5 h-3.5" /> Confirm
                    </button>
                  )}
                  <button onClick={() => downloadBlob(`/goods-receipts/${g.id}/labels-pdf`, `${g.grnNumber}-labels.pdf`)} className="px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-800 font-semibold inline-flex items-center gap-1">
                    <FileDown className="w-3.5 h-3.5" /> Barcode PDF
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createGrn} className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-xl text-xs">
            <h3 className="text-lg font-bold text-slate-900">Record Goods Receipt (GRN)</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl">{err}</div>}
            {!activePo ? (
              <div className="p-3 bg-amber-50 text-amber-800 rounded-xl">No approved/confirmed Purchase Orders available to receive.</div>
            ) : (
              <div className="grid grid-cols-2 gap-3">
                <div className="col-span-2">
                  <label className="block font-semibold mb-1">Approved Purchase Order</label>
                  <select value={activePo.id} onChange={(e) => {
                    const po = receivablePos.find((p) => p.id === Number(e.target.value));
                    setSelectedPoId(Number(e.target.value));
                    if (po?.lines?.[0]) {
                      setForm({ ...form, poLineId: po.lines[0].id, receivedQty: po.lines[0].orderedQty - po.lines[0].receivedQty });
                    }
                  }} className="w-full border rounded-xl px-3 py-2">
                    {receivablePos.map((p) => <option key={p.id} value={p.id}>{p.poNumber} ({p.status})</option>)}
                  </select>
                </div>
                <div className="col-span-2">
                  <label className="block font-semibold mb-1">PO Line Item</label>
                  <select value={form.poLineId || activePo.lines[0]?.id} onChange={(e) => {
                    const line = activePo.lines.find((l: any) => l.id === Number(e.target.value));
                    setForm({ ...form, poLineId: Number(e.target.value), receivedQty: line ? line.orderedQty - line.receivedQty : form.receivedQty });
                  }} className="w-full border rounded-xl px-3 py-2">
                    {activePo.lines.map((l: any) => (
                      <option key={l.id} value={l.id}>{matMap[l.materialId]} — Remaining: {l.orderedQty - l.receivedQty} {l.uom}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block font-semibold mb-1">Received Qty</label>
                  <input type="number" required value={form.receivedQty} onChange={(e) => setForm({ ...form, receivedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
                </div>
                <div>
                  <label className="block font-semibold mb-1">Number of Fabric Rolls</label>
                  <input type="number" min={1} required value={form.rollCount} onChange={(e) => setForm({ ...form, rollCount: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
                </div>
                <div>
                  <label className="block font-semibold mb-1">Dye Shade Code</label>
                  <input required value={form.shadeCode} onChange={(e) => setForm({ ...form, shadeCode: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
                </div>
                <div>
                  <label className="block font-semibold mb-1">Delivery Note #</label>
                  <input value={form.deliveryNoteNo} onChange={(e) => setForm({ ...form, deliveryNoteNo: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
                </div>
              </div>
            )}
            <div className="p-3 bg-blue-50 text-blue-800 rounded-xl text-[11px]">
              Confirming receipt automatically creates {form.rollCount} unique barcoded fabric rolls and locks them in QA Pending Inspection until approved.
            </div>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              {activePo && <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Confirm &amp; Generate Rolls</button>}
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
