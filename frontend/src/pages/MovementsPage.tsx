import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';

export const MovementsPage: React.FC = () => {
  const [typeFilter, setTypeFilter] = useState('');
  const { data: txs = [] } = useQuery<any[]>({ queryKey: ['txs'], queryFn: async () => (await api.get('/inventory/transactions')).data.data });

  const filtered = typeFilter ? txs.filter((t) => t.transactionType === typeFilter) : txs;

  return (
    <div className="space-y-6">
      <PageHeader
        title="Inventory Movement Ledger"
        subtitle="Immutable double-checked audit trail of every stock receipt, release, reservation, transfer & production issue"
        actions={
          <select value={typeFilter} onChange={(e) => setTypeFilter(e.target.value)} className="border rounded-xl px-3 py-2 text-xs bg-white">
            <option value="">All Movement Types</option>
            <option value="PURCHASE_RECEIPT">PURCHASE_RECEIPT</option>
            <option value="QUALITY_RELEASE">QUALITY_RELEASE</option>
            <option value="PRODUCTION_ISSUE">PRODUCTION_ISSUE</option>
            <option value="PRODUCTION_RETURN">PRODUCTION_RETURN</option>
            <option value="TRANSFER_OUT">TRANSFER_OUT</option>
            <option value="TRANSFER_IN">TRANSFER_IN</option>
            <option value="STOCK_ADJUSTMENT">STOCK_ADJUSTMENT</option>
          </select>
        }
      />
      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Reference #</th><th className="py-2.5">Type</th><th className="py-2.5">Source Document</th>
              <th className="py-2.5 text-right">Qty Delta</th><th className="py-2.5 text-right">Balance After</th><th className="py-2.5">Remarks</th><th className="py-2.5">Timestamp</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {filtered.map((t) => (
              <tr key={t.id}>
                <td className="py-2.5 font-mono font-bold text-slate-800">{t.referenceNo}</td>
                <td className="py-2.5"><StatusBadge status={t.transactionType} /></td>
                <td className="py-2.5 text-slate-600">{t.sourceDocNo || t.sourceDocType || '-'}</td>
                <td className={`py-2.5 text-right font-mono font-bold ${Number(t.quantity) >= 0 ? 'text-emerald-600' : 'text-rose-600'}`}>
                  {Number(t.quantity) > 0 ? `+${t.quantity}` : t.quantity}
                </td>
                <td className="py-2.5 text-right font-mono">{t.balanceAfter}</td>
                <td className="py-2.5 text-slate-500">{t.remarks}</td>
                <td className="py-2.5 text-slate-400">{new Date(t.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
