import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { ShieldAlert, CheckCircle2 } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';

export const NcrPage: React.FC = () => {
  const qc = useQueryClient();
  const [closeTarget, setCloseTarget] = useState<any>(null);
  const [rootCause, setRootCause] = useState('Supplier dyeing batch inconsistency; replacement roll requested');

  const { data: ncrs = [] } = useQuery<any[]>({ queryKey: ['ncrs'], queryFn: async () => (await api.get('/quality/ncr')).data.data });

  const closeNcr = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post(`/quality/ncr/${closeTarget.id}/close?rootCause=${encodeURIComponent(rootCause)}`);
    setCloseTarget(null);
    qc.invalidateQueries({ queryKey: ['ncrs'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader title="Non-Conformance Reports (NCR)" subtitle="Track rejected material quarantine, supplier root causes, corrective actions & closure" />
      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">NCR #</th><th className="py-2.5">Defect Summary</th><th className="py-2.5">Rejected Qty</th>
              <th className="py-2.5">Severity</th><th className="py-2.5">Disposition</th><th className="py-2.5">Status</th><th className="py-2.5 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {ncrs.length === 0 ? (
              <tr><td colSpan={7} className="py-8 text-center text-slate-400">No active Non-Conformance Reports</td></tr>
            ) : ncrs.map((n) => (
              <tr key={n.id}>
                <td className="py-3 font-mono font-bold text-rose-700 flex items-center gap-1.5"><ShieldAlert className="w-4 h-4" />{n.ncrNumber}</td>
                <td className="py-3 max-w-md">{n.defectSummary}</td>
                <td className="py-3 font-mono font-bold">{n.rejectedQty}</td>
                <td className="py-3"><StatusBadge status={n.severity} /></td>
                <td className="py-3"><StatusBadge status={n.disposition} /></td>
                <td className="py-3"><StatusBadge status={n.status} /></td>
                <td className="py-3 text-right">
                  {n.status !== 'CLOSED' && (
                    <button onClick={() => setCloseTarget(n)} className="px-3 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-semibold inline-flex items-center gap-1">
                      <CheckCircle2 className="w-3.5 h-3.5" /> Verify &amp; Close
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {closeTarget && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={closeNcr} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Close NCR {closeTarget.ncrNumber}</h3>
            <textarea rows={3} required value={rootCause} onChange={(e) => setRootCause(e.target.value)} className="w-full border rounded-xl p-3" placeholder="Root cause & supplier resolution" />
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setCloseTarget(null)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-emerald-600 text-white font-semibold">Close NCR</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
