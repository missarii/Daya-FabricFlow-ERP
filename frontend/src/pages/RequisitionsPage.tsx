import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Send, CheckCircle, XCircle, ArrowRightCircle } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material, Supplier } from '../types/erp';

export const RequisitionsPage: React.FC = () => {
  const qc = useQueryClient();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({
    requestingDepartment: 'Trouser Production Line A',
    productionRef: 'PROD-2026-0001',
    priority: 'HIGH',
    notes: '',
    materialId: 1,
    requestedQty: 5000
  });

  const { data: prs = [] } = useQuery<any[]>({
    queryKey: ['prs'],
    queryFn: async () => (await api.get('/purchase-requisitions')).data.data
  });
  const { data: materials = [] } = useQuery<Material[]>({
    queryKey: ['materials'],
    queryFn: async () => (await api.get('/materials')).data.data
  });
  const { data: suppliers = [] } = useQuery<Supplier[]>({
    queryKey: ['suppliers'],
    queryFn: async () => (await api.get('/suppliers')).data.data
  });
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m]));

  const createPr = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/purchase-requisitions', {
      requestingDepartment: form.requestingDepartment,
      productionRef: form.productionRef,
      priority: form.priority,
      notes: form.notes,
      lines: [{ materialId: form.materialId, requestedQty: form.requestedQty }]
    });
    setOpen(false);
    qc.invalidateQueries({ queryKey: ['prs'] });
  };

  const convertToPo = async (pr: any) => {
    const sup = suppliers.find((s) => s.approvalStatus === 'APPROVED');
    if (!sup) return;
    await api.post('/purchase-orders', {
      supplierId: sup.id,
      requisitionId: pr.id,
      deliveryWarehouseId: 1,
      taxRate: 0,
      discountAmount: 0,
      deliveryCharge: 0,
      notes: `Converted from ${pr.prNumber}`,
      lines: pr.lines.map((l: any) => ({
        materialId: l.materialId,
        prLineId: l.id,
        orderedQty: l.requestedQty,
        uom: l.uom,
        unitPrice: l.estimatedUnitPrice || matMap[l.materialId]?.standardPrice || 2.5
      }))
    });
    qc.invalidateQueries({ queryKey: ['prs'] });
    qc.invalidateQueries({ queryKey: ['pos'] });
    navigate('/purchase-orders');
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Purchase Requisitions"
        subtitle="Departmental material requests, manager approvals, and PO conversion"
        actions={
          <button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5">
            <Plus className="w-4 h-4" /> New Requisition
          </button>
        }
      />

      <div className="bg-white rounded-2xl border border-slate-200/80 p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5 px-2">PR Number</th>
              <th className="py-2.5 px-2">Department</th>
              <th className="py-2.5 px-2">Production Ref</th>
              <th className="py-2.5 px-2">Requested Items</th>
              <th className="py-2.5 px-2">Priority</th>
              <th className="py-2.5 px-2">Status</th>
              <th className="py-2.5 px-2 text-right">Workflow Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {prs.map((pr) => (
              <tr key={pr.id} className="hover:bg-slate-50">
                <td className="py-3 px-2 font-mono font-bold text-slate-900">{pr.prNumber}</td>
                <td className="py-3 px-2">{pr.requestingDepartment}</td>
                <td className="py-3 px-2 font-mono text-slate-500">{pr.productionRef || '-'}</td>
                <td className="py-3 px-2">
                  {pr.lines?.map((l: any) => (
                    <div key={l.id} className="text-[11px]">
                      <span className="font-semibold">{matMap[l.materialId]?.materialCode || l.materialId}</span>: {l.requestedQty} {l.uom}
                    </div>
                  ))}
                </td>
                <td className="py-3 px-2"><StatusBadge status={pr.priority} /></td>
                <td className="py-3 px-2"><StatusBadge status={pr.status} /></td>
                <td className="py-3 px-2 text-right space-x-1.5">
                  {pr.status === 'DRAFT' && (
                    <button onClick={async () => { await api.post(`/purchase-requisitions/${pr.id}/submit`); qc.invalidateQueries({ queryKey: ['prs'] }); }} className="px-2.5 py-1 rounded-lg bg-sky-50 text-sky-700 font-semibold inline-flex items-center gap-1">
                      <Send className="w-3 h-3" /> Submit
                    </button>
                  )}
                  {(pr.status === 'SUBMITTED' || pr.status === 'UNDER_REVIEW') && (
                    <>
                      <button onClick={async () => { await api.post(`/purchase-requisitions/${pr.id}/approve?approve=true`); qc.invalidateQueries({ queryKey: ['prs'] }); }} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-semibold inline-flex items-center gap-1">
                        <CheckCircle className="w-3 h-3" /> Approve
                      </button>
                      <button onClick={async () => { await api.post(`/purchase-requisitions/${pr.id}/approve?approve=false&reason=Budget`); qc.invalidateQueries({ queryKey: ['prs'] }); }} className="px-2.5 py-1 rounded-lg bg-rose-50 text-rose-700 font-semibold inline-flex items-center gap-1">
                        <XCircle className="w-3 h-3" /> Reject
                      </button>
                    </>
                  )}
                  {pr.status === 'APPROVED' && (
                    <button onClick={() => convertToPo(pr)} className="px-2.5 py-1 rounded-lg bg-blue-600 text-white font-semibold inline-flex items-center gap-1">
                      <ArrowRightCircle className="w-3 h-3" /> Convert to PO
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
          <form onSubmit={createPr} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-4 shadow-xl text-xs">
            <h3 className="text-lg font-bold text-slate-900">Create Purchase Requisition</h3>
            <input required placeholder="Department" value={form.requestingDepartment} onChange={(e) => setForm({ ...form, requestingDepartment: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <input placeholder="Production Order Ref" value={form.productionRef} onChange={(e) => setForm({ ...form, productionRef: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <select value={form.materialId} onChange={(e) => setForm({ ...form, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <input type="number" required placeholder="Requested Quantity" value={form.requestedQty} onChange={(e) => setForm({ ...form, requestedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <select value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })} className="w-full border rounded-xl px-3 py-2">
              <option value="NORMAL">NORMAL</option><option value="HIGH">HIGH</option><option value="CRITICAL">CRITICAL</option>
            </select>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Create PR</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
