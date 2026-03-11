import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';

export const InventoryPage: React.FC = () => {
  const { data: balances = [] } = useQuery<any[]>({
    queryKey: ['balances'],
    queryFn: async () => (await api.get('/inventory/balances')).data.data
  });

  return (
    <div className="space-y-6">
      <PageHeader
        title="Real-Time Inventory Balances"
        subtitle="Available Stock = Physical Stock - Reserved - Quarantined - Damaged"
      />
      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Material</th><th className="py-2.5">Warehouse</th>
              <th className="py-2.5 text-right">Physical</th><th className="py-2.5 text-right">Available</th>
              <th className="py-2.5 text-right">Reserved</th><th className="py-2.5 text-right">Quarantined</th>
              <th className="py-2.5 text-right">In-Transit</th><th className="py-2.5 text-right">Valuation ($)</th>
              <th className="py-2.5">Health</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {balances.map((b) => {
              const health = Number(b.availableQty) <= Number(b.safetyStock) ? 'CRITICAL' : Number(b.availableQty) <= Number(b.reorderLevel) ? 'LOW_STOCK' : 'HEALTHY';
              return (
                <tr key={b.balanceId} className="hover:bg-slate-50">
                  <td className="py-3">
                    <div className="font-mono font-bold text-blue-700">{b.materialCode}</div>
                    <div className="text-[11px] text-slate-500">{b.materialName}</div>
                  </td>
                  <td className="py-3 font-semibold">{b.warehouseCode}</td>
                  <td className="py-3 text-right font-mono">{b.physicalQty} {b.uom}</td>
                  <td className="py-3 text-right font-mono font-bold text-emerald-700">{b.availableQty}</td>
                  <td className="py-3 text-right font-mono text-violet-700">{b.reservedQty}</td>
                  <td className="py-3 text-right font-mono text-rose-600">{b.quarantinedQty}</td>
                  <td className="py-3 text-right font-mono text-sky-600">{b.inTransitQty}</td>
                  <td className="py-3 text-right font-mono font-bold">${Number(b.inventoryValue).toLocaleString()}</td>
                  <td className="py-3"><StatusBadge status={health} /></td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
};
