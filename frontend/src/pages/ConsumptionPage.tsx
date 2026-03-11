import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, RotateCcw } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { Material } from '../types/erp';

export const ConsumptionPage: React.FC = () => {
  const qc = useQueryClient();
  const [consOpen, setConsOpen] = useState(false);
  const [retOpen, setRetOpen] = useState(false);
  const [err, setErr] = useState('');
  const [consForm, setConsForm] = useState({
    productionOrderId: 1, materialId: 1, issuedQty: 500, actualConsumedQty: 460,
    returnedQty: 20, wastageQty: 20, wastageReason: 'End-of-lay cutting allowance'
  });
  const [retForm, setRetForm] = useState({
    issueId: 1, productionOrderId: 1, materialId: 1, warehouseId: 1, returnedQty: 20, returnReason: 'Unused remnant returned to warehouse'
  });

  const { data: consumptions = [] } = useQuery<any[]>({ queryKey: ['consumptions'], queryFn: async () => (await api.get('/material-consumption')).data.data });
  const { data: returns = [] } = useQuery<any[]>({ queryKey: ['returns'], queryFn: async () => (await api.get('/material-returns')).data.data });
  const { data: orders = [] } = useQuery<any[]>({ queryKey: ['prod-orders'], queryFn: async () => (await api.get('/production-orders')).data.data });
  const { data: issues = [] } = useQuery<any[]>({ queryKey: ['issues'], queryFn: async () => (await api.get('/material-issues')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));

  const saveConsumption = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr('');
    try {
      await api.post('/material-consumption', consForm);
      setConsOpen(false);
      qc.invalidateQueries({ queryKey: ['consumptions'] });
      qc.invalidateQueries({ queryKey: ['prod-orders'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Reconciliation error');
    }
  };

  const saveReturn = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr('');
    try {
      await api.post('/material-returns', retForm);
      setRetOpen(false);
      qc.invalidateQueries({ queryKey: ['returns'] });
      qc.invalidateQueries({ queryKey: ['balances'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Return failed');
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Production Returns, Consumption & Wastage"
        subtitle="Reconcile Issued = Actual Consumed + Returned Unused + Wastage with reason codes"
        actions={
          <>
            <button onClick={() => setRetOpen(true)} className="px-3.5 py-2 rounded-xl bg-white border text-xs font-semibold flex items-center gap-1.5">
              <RotateCcw className="w-4 h-4 text-emerald-600" /> Return Unused Fabric
            </button>
            <button onClick={() => setConsOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5">
              <Plus className="w-4 h-4" /> Record Consumption &amp; Wastage
            </button>
          </>
        }
      />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border p-5 shadow-sm overflow-x-auto">
          <h3 className="text-sm font-bold mb-3">Consumption &amp; Wastage Reconciliation</h3>
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b text-slate-400 text-left">
                <th className="py-2">Order</th><th className="py-2">Material</th><th className="py-2 text-right">Issued</th>
                <th className="py-2 text-right">Consumed</th><th className="py-2 text-right">Returned</th><th className="py-2 text-right">Wastage</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {consumptions.length === 0 ? <tr><td colSpan={6} className="py-6 text-center text-slate-400">No consumption records yet</td></tr> : consumptions.map((c) => (
                <tr key={c.id}>
                  <td className="py-2.5 font-mono">PROD #{c.productionOrderId}</td>
                  <td className="py-2.5 font-semibold">{matMap[c.materialId] || c.materialId}</td>
                  <td className="py-2.5 text-right font-mono">{c.issuedQty}</td>
                  <td className="py-2.5 text-right font-mono text-emerald-700 font-bold">{c.actualConsumedQty}</td>
                  <td className="py-2.5 text-right font-mono">{c.returnedQty}</td>
                  <td className="py-2.5 text-right font-mono text-rose-600 font-bold">{c.wastageQty}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="bg-white rounded-2xl border p-5 shadow-sm overflow-x-auto">
          <h3 className="text-sm font-bold mb-3">Material Returns to Warehouse</h3>
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b text-slate-400 text-left">
                <th className="py-2">Return #</th><th className="py-2">Material</th><th className="py-2 text-right">Qty</th><th className="py-2">Reason</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {returns.length === 0 ? <tr><td colSpan={4} className="py-6 text-center text-slate-400">No returns recorded</td></tr> : returns.map((r) => (
                <tr key={r.id}>
                  <td className="py-2.5 font-mono font-bold">{r.returnNumber}</td>
                  <td className="py-2.5">{matMap[r.materialId] || r.materialId}</td>
                  <td className="py-2.5 text-right font-mono text-emerald-600 font-bold">+{r.returnedQty}</td>
                  <td className="py-2.5 text-slate-500">{r.returnReason}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {consOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={saveConsumption} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Record Consumption &amp; Wastage</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl">{err}</div>}
            <select value={consForm.productionOrderId} onChange={(e) => setConsForm({ ...consForm, productionOrderId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {orders.map((o) => <option key={o.id} value={o.id}>{o.orderNumber}</option>)}
            </select>
            <select value={consForm.materialId} onChange={(e) => setConsForm({ ...consForm, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode} - {m.materialName}</option>)}
            </select>
            <div className="grid grid-cols-2 gap-2">
              <div><label className="block font-semibold mb-1">Issued Qty</label><input type="number" value={consForm.issuedQty} onChange={(e) => setConsForm({ ...consForm, issuedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div><label className="block font-semibold mb-1">Actual Consumed</label><input type="number" value={consForm.actualConsumedQty} onChange={(e) => setConsForm({ ...consForm, actualConsumedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div><label className="block font-semibold mb-1">Returned Unused</label><input type="number" value={consForm.returnedQty} onChange={(e) => setConsForm({ ...consForm, returnedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div><label className="block font-semibold mb-1">Wastage Qty</label><input type="number" value={consForm.wastageQty} onChange={(e) => setConsForm({ ...consForm, wastageQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
            </div>
            <input required placeholder="Wastage Reason" value={consForm.wastageReason} onChange={(e) => setConsForm({ ...consForm, wastageReason: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setConsOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Reconcile &amp; Save</button>
            </div>
          </form>
        </div>
      )}

      {retOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={saveReturn} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Return Unused Material to Warehouse</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl">{err}</div>}
            <select value={retForm.issueId} onChange={(e) => setRetForm({ ...retForm, issueId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {issues.map((i) => <option key={i.id} value={i.id}>{i.issueNumber}</option>)}
            </select>
            <select value={retForm.materialId} onChange={(e) => setRetForm({ ...retForm, materialId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {materials.map((m) => <option key={m.id} value={m.id}>{m.materialCode}</option>)}
            </select>
            <input type="number" required placeholder="Returned Qty" value={retForm.returnedQty} onChange={(e) => setRetForm({ ...retForm, returnedQty: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" />
            <input required placeholder="Reason" value={retForm.returnReason} onChange={(e) => setRetForm({ ...retForm, returnReason: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setRetOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-emerald-600 text-white font-semibold">Confirm Return</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
