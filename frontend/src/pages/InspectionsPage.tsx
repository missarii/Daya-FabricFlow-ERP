import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { ClipboardCheck } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material } from '../types/erp';

export const InspectionsPage: React.FC = () => {
  const qc = useQueryClient();
  const [active, setActive] = useState<any>(null);
  const [form, setForm] = useState({
    result: 'ACCEPTED', measuredWidth: 58, measuredGsm: 180, measuredLength: 500,
    shadeConsistency: 'PASS', holesCount: 0, stainsCount: 0, weavingDefects: 0, remarks: ''
  });

  const { data: inspections = [] } = useQuery<any[]>({ queryKey: ['inspections'], queryFn: async () => (await api.get('/quality/inspections')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m.materialCode]));

  const submitInspection = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post(`/quality/inspections/${active.id}/complete`, { ...form, defects: [] });
    setActive(null);
    qc.invalidateQueries({ queryKey: ['inspections'] });
    qc.invalidateQueries({ queryKey: ['rolls'] });
    qc.invalidateQueries({ queryKey: ['ncrs'] });
    qc.invalidateQueries({ queryKey: ['balances'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader title="Quality Inspection Queue" subtitle="Inspect received fabric rolls for width, GSM, shade consistency & defects before releasing to available stock" />

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Inspection #</th><th className="py-2.5">Material</th><th className="py-2.5">Roll ID</th>
              <th className="py-2.5">Measurements</th><th className="py-2.5">Defect Pts</th><th className="py-2.5">Result</th><th className="py-2.5 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {inspections.length === 0 ? (
              <tr><td colSpan={7} className="py-8 text-center text-slate-400">No inspections in queue. Receive a GRN to generate roll inspections.</td></tr>
            ) : inspections.map((i) => (
              <tr key={i.id} className="hover:bg-slate-50">
                <td className="py-3 font-mono font-bold text-slate-900">{i.inspectionNumber}</td>
                <td className="py-3 font-semibold">{matMap[i.materialId] || i.materialId}</td>
                <td className="py-3 font-mono">Roll #{i.rollId || '-'}</td>
                <td className="py-3 text-slate-600">{i.measuredWidth}" / {i.measuredGsm} GSM / {i.measuredLength}M • Shade: {i.shadeConsistency}</td>
                <td className="py-3 font-mono">{i.totalDefectPts}</td>
                <td className="py-3"><StatusBadge status={i.result} /></td>
                <td className="py-3 text-right">
                  {i.result === 'PENDING' && (
                    <button
                      onClick={() => {
                        setActive(i);
                        setForm({
                          result: 'ACCEPTED', measuredWidth: i.measuredWidth || 58, measuredGsm: i.measuredGsm || 180,
                          measuredLength: i.measuredLength || 500, shadeConsistency: 'PASS',
                          holesCount: 0, stainsCount: 0, weavingDefects: 0, remarks: ''
                        });
                      }}
                      className="px-3 py-1.5 rounded-lg bg-blue-600 text-white font-semibold inline-flex items-center gap-1"
                    >
                      <ClipboardCheck className="w-3.5 h-3.5" /> Inspect
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {active && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={submitInspection} className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-xl text-xs">
            <h3 className="text-lg font-bold">Complete Quality Inspection — {active.inspectionNumber}</h3>
            <div className="grid grid-cols-2 gap-3">
              <div><label className="block font-semibold mb-1">Measured Width (in)</label><input type="number" step="0.1" value={form.measuredWidth} onChange={(e) => setForm({ ...form, measuredWidth: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div><label className="block font-semibold mb-1">Measured GSM</label><input type="number" step="0.1" value={form.measuredGsm} onChange={(e) => setForm({ ...form, measuredGsm: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div><label className="block font-semibold mb-1">Measured Length</label><input type="number" step="0.1" value={form.measuredLength} onChange={(e) => setForm({ ...form, measuredLength: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div><label className="block font-semibold mb-1">Shade Consistency</label>
                <select value={form.shadeConsistency} onChange={(e) => setForm({ ...form, shadeConsistency: e.target.value })} className="w-full border rounded-xl px-3 py-2">
                  <option value="PASS">PASS</option><option value="FAIL">FAIL</option>
                </select>
              </div>
              <div><label className="block font-semibold mb-1">Fabric Holes</label><input type="number" min={0} value={form.holesCount} onChange={(e) => setForm({ ...form, holesCount: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div><label className="block font-semibold mb-1">Stains / Weaving Defects</label><input type="number" min={0} value={form.stainsCount} onChange={(e) => setForm({ ...form, stainsCount: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2" /></div>
              <div className="col-span-2"><label className="block font-semibold mb-1">Inspection Decision</label>
                <select value={form.result} onChange={(e) => setForm({ ...form, result: e.target.value })} className="w-full border rounded-xl px-3 py-2 font-semibold">
                  <option value="ACCEPTED">ACCEPTED (Release to Available Stock)</option>
                  <option value="CONDITIONAL_ACCEPTANCE">CONDITIONAL_ACCEPTANCE</option>
                  <option value="REJECTED">REJECTED (Quarantine &amp; Open NCR)</option>
                  <option value="PENDING_REINSPECTION">PENDING_REINSPECTION</option>
                </select>
              </div>
              <div className="col-span-2"><label className="block font-semibold mb-1">Inspector Remarks</label><input value={form.remarks} onChange={(e) => setForm({ ...form, remarks: e.target.value })} className="w-full border rounded-xl px-3 py-2" placeholder="Observations / defect locations..." /></div>
            </div>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setActive(null)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Submit Decision</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
