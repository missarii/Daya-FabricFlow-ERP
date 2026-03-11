import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, CheckCircle, FileDown, ThumbsUp, Ban } from 'lucide-react';
import { api, downloadBlob } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material, Supplier, Warehouse } from '../types/erp';

export const PurchaseOrdersPage: React.FC = () => {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [err, setErr] = useState('');
  const [form, setForm] = useState({
    supplierId: 1, deliveryWarehouseId: 1, taxRate: 0, discountAmount: 0, deliveryCharge: 0,
    notes: '', materialId: 1, orderedQty: 5000, unitPrice: 2.5
  });

  const { data: pos = [] } = useQuery<any[]>({ queryKey: ['pos'], queryFn: async () => (await api.get('/purchase-orders')).data.data });
  const { data: suppliers = [] } = useQuery<Supplier[]>({ queryKey: ['suppliers'], queryFn: async () => (await api.get('/suppliers')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });
  const { data: warehouses = [] } = useQuery<Warehouse[]>({ queryKey: ['warehouses'], queryFn: async () => (await api.get('/warehouses')).data.data });

  const supMap = Object.fromEntries(suppliers.map((s) => [s.id, s.companyName]));
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m]));

  const createPo = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr('');
    try {
      await api.post('/purchase-orders', {
        supplierId: form.supplierId,
        deliveryWarehouseId: form.deliveryWarehouseId,
        taxRate: form.taxRate,
        discountAmount: form.discountAmount,
        deliveryCharge: form.deliveryCharge,
        notes: form.notes,
        lines: [{ materialId: form.materialId, orderedQty: form.orderedQty, unitPrice: form.unitPrice }]
      });
      setOpen(false);
      qc.invalidateQueries({ queryKey: ['pos'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Error creating PO');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Purchase Order Management"
        subtitle="Official supplier purchase orders, multi-tier approvals, confirmations & PDF exports"
        actions={
          <button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5">
            <Plus className="w-4 h-4" /> Create Purchase Order
          </button>
        }
      />

      <div className="bg-white rounded-2xl border border-slate-200/80 p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5 px-2">PO Number</th>
              <th className="py-2.5 px-2">Supplier</th>
              <th className="py-2.5 px-2">Line Items &amp; Progress</th>
              <th className="py-2.5 px-2 text-right">Total Amount</th>
              <th className="py-2.5 px-2">Expected Delivery</th>
              <th className="py-2.5 px-2">Status</th>
              <th className="py-2.5 px-2 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {pos.map((po) => (
              <tr key={po.id} className="hover:bg-slate-50">
                <td className="py-3 px-2 font-mono font-bold text-blue-700">{po.poNumber}</td>
                <td className="py-3 px-2 font-semibold">{supMap[po.supplierId] || po.supplierId}</td>
                <td className="py-3 px-2">
                  {po.lines?.map((l: any) => (
                    <div key={l.id} className="text-[11px]">
                      <span className="font-semibold">{matMap[l.materialId]?.materialCode || l.materialId}</span>: {l.receivedQty}/{l.orderedQty} {l.uom} @ ${l.unitPrice}
                    </div>
                  ))}
                </td>
                <td className="py-3 px-2 text-right font-mono font-bold">{po.currency} {Number(po.totalAmount).toLocaleString()}</td>
                <td className="py-3 px-2 text-slate-500">{po.expectedDeliveryDate}</td>
                <td className="py-3 px-2"><StatusBadge status={po.status} /></td>
                <td className="py-3 px-2 text-right space-x-1">
                  {(po.status === 'DRAFT' || po.status === 'PENDING_APPROVAL') && (
                    <button onClick={async () => { await api.post(`/purchase-orders/${po.id}/approve`); qc.invalidateQueries({ queryKey: ['pos'] }); }} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-semibold inline-flex items-center gap-1">
                      <CheckCircle className="w-3 h-3" /> Approve
                    </button>
                  )}
                  {po.status === 'APPROVED' && (
                    <button onClick={async () => { await api.post(`/purchase-orders/${po.id}/confirm`); qc.invalidateQueries({ queryKey: ['pos'] }); }} className="px-2.5 py-1 rounded-lg bg-blue-50 text-blue-700 font-semibold inline-flex items-center gap-1">
                      <ThumbsUp className="w-3 h-3" /> Confirm
                    </button>
                  )}
                  {['DRAFT', 'PENDING_APPROVAL', 'APPROVED'].includes(po.status) && (
                    <button onClick={async () => { await api.post(`/purchase-orders/${po.id}/cancel`); qc.invalidateQueries({ queryKey: ['pos'] }); }} className="p-1.5 rounded-lg hover:bg-rose-50 text-rose-600" title="Cancel PO">
                      <Ban className="w-3.5 h-3.5 inline" />
                    </button>
                  )}
                  <button onClick={() => downloadBlob(`/purchase-orders/${po.id}/pdf`, `${po.poNumber}.pdf`)} className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-700" title="Download PDF">
                    <FileDown className="w-4 h-4 inline" />
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createPo} className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-xl text-xs">
            <h3 className="text-lg font-bold text-slate-900">Create Purchase Order</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl">{err}</div>}
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block font-semibold mb-1">Approved Supplier</label>
                <select value={form.supplierId} onChange={(e) => setForm({ ...form, supplierId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
                  {suppliers.filter((s) => s.approvalStatus === 'APPROVED').map((s) => <option key={s.id} value={s.id}>{s.companyName}</option>)}
                </select>
              </div>
              <div>
                <label className="block font-semibold mb-1">Delivery Warehouse</label>
                <select value={form.deliveryWarehouseId} onChange={(e) => setForm({ ...form, deliveryWarehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
                  {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseName}</option>)}
                </select>
              </div>
              <div>
                <label className="block font-semibold mb-1">Material</label>
                <select value={form.materialId} onChange={(e) => {
                  const m = matMap[Number(e.target.value)];
                  setForm({ ...form, materialId: Number(e.target.value), unitPrice: m?.standardPrice || 2.5 });
                }} className="w-full border rounded-xl px-3 py-2">
                  {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
                </select>
              </div>
              <div>
                <label className="block font-semibold mb-1">Ordered Quantity</label>
                <input type="number" required value={form.orderedQty} onChange={(e) => setForm({ ...form, orderedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
              </div>
              <div>
                <label className="block font-semibold mb-1">Unit Price ($)</label>
                <input type="number" step="0.01" required value={form.unitPrice} onChange={(e) => setForm({ ...form, unitPrice: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
              </div>
              <div>
                <label className="block font-semibold mb-1">Tax %</label>
                <input type="number" step="0.1" value={form.taxRate} onChange={(e) => setForm({ ...form, taxRate: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
              </div>
            </div>
            <div className="p-3 bg-slate-50 rounded-xl flex justify-between font-bold">
              <span>Estimated Total:</span>
              <span>${(form.orderedQty * form.unitPrice * (1 + form.taxRate / 100)).toFixed(2)}</span>
            </div>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Submit for Approval</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
