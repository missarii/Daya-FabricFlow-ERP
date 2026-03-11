import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, MapPin, ArrowDownToLine } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { FabricRoll, Warehouse, WarehouseLocation } from '../types/erp';

export const WarehousesPage: React.FC = () => {
  const qc = useQueryClient();
  const [locOpen, setLocOpen] = useState(false);
  const [putOpen, setPutOpen] = useState(false);
  const [locForm, setLocForm] = useState({ warehouseId: 1, zoneCode: 'FABRIC-A', aisleCode: 'A-01', rackCode: 'R-06', shelfCode: 'S-01', binCode: 'B-001', maxCapacity: 5000, locationType: 'STANDARD' });
  const [putForm, setPutForm] = useState({ rollId: 1, locationId: 1 });

  const { data: warehouses = [] } = useQuery<Warehouse[]>({ queryKey: ['warehouses'], queryFn: async () => (await api.get('/warehouses')).data.data });
  const { data: locations = [] } = useQuery<WarehouseLocation[]>({ queryKey: ['locations'], queryFn: async () => (await api.get('/warehouses/locations')).data.data });
  const { data: rolls = [] } = useQuery<FabricRoll[]>({ queryKey: ['rolls'], queryFn: async () => (await api.get('/fabric-rolls')).data.data });

  const addLocation = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post(`/warehouses/${locForm.warehouseId}/locations`, locForm);
    setLocOpen(false);
    qc.invalidateQueries({ queryKey: ['locations'] });
  };

  const doPutAway = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post(`/warehouses/put-away?rollId=${putForm.rollId}&locationId=${putForm.locationId}`);
    setPutOpen(false);
    qc.invalidateQueries({ queryKey: ['locations'] });
    qc.invalidateQueries({ queryKey: ['rolls'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Warehouse & 7-Level Bin Hierarchy"
        subtitle="Company → Warehouse → Zone → Aisle → Rack → Shelf → Bin capacity & put-away control"
        actions={
          <>
            <button onClick={() => setPutOpen(true)} className="px-3.5 py-2 rounded-xl bg-white border text-xs font-semibold flex items-center gap-1.5">
              <ArrowDownToLine className="w-4 h-4 text-emerald-600" /> Roll Put-Away
            </button>
            <button onClick={() => setLocOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5">
              <Plus className="w-4 h-4" /> Add Bin Location
            </button>
          </>
        }
      />

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {warehouses.map((w) => (
          <div key={w.id} className="bg-white rounded-2xl border p-5 shadow-sm">
            <div className="flex justify-between items-start">
              <div>
                <div className="text-xs font-mono font-bold text-blue-600">{w.warehouseCode}</div>
                <h3 className="text-base font-bold text-slate-900">{w.warehouseName}</h3>
                <p className="text-xs text-slate-500">{w.companyName} • {w.address}, {w.city}</p>
              </div>
              <StatusBadge status={w.status} />
            </div>
            <div className="mt-4 text-xs text-slate-600">
              Capacity: <span className="font-mono font-bold">{Number(w.totalCapacity).toLocaleString()} {w.capacityUom}</span>
            </div>
          </div>
        ))}
      </div>

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <h3 className="text-sm font-bold mb-3">Storage Locations &amp; Utilization</h3>
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2">Location Code</th><th className="py-2">Zone / Aisle / Rack / Shelf / Bin</th>
              <th className="py-2">Type</th><th className="py-2">Utilization</th><th className="py-2">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {locations.map((l) => {
              const pct = Math.min(100, Math.round((l.occupiedQty / Math.max(1, l.maxCapacity)) * 100));
              return (
                <tr key={l.id}>
                  <td className="py-3 font-mono font-bold text-slate-900 flex items-center gap-1.5"><MapPin className="w-3.5 h-3.5 text-blue-600" />{l.locationCode}</td>
                  <td className="py-3 text-slate-600">{l.zoneCode} / {l.aisleCode} / {l.rackCode} / {l.shelfCode} / {l.binCode}</td>
                  <td className="py-3"><StatusBadge status={l.locationType} /></td>
                  <td className="py-3 w-56">
                    <div className="flex items-center gap-2">
                      <div className="flex-1 h-2 bg-slate-100 rounded-full overflow-hidden">
                        <div className="h-full bg-blue-600 rounded-full" style={{ width: `${pct}%` }} />
                      </div>
                      <span className="font-mono text-[11px]">{l.occupiedQty}/{l.maxCapacity}</span>
                    </div>
                  </td>
                  <td className="py-3"><StatusBadge status={l.status} /></td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {locOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={addLocation} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Define Storage Bin</h3>
            <select value={locForm.warehouseId} onChange={(e) => setLocForm({ ...locForm, warehouseId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {warehouses.map((w) => <option key={w.id} value={w.id}>{w.warehouseName}</option>)}
            </select>
            <div className="grid grid-cols-2 gap-2">
              <input placeholder="Zone" value={locForm.zoneCode} onChange={(e) => setLocForm({ ...locForm, zoneCode: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Aisle" value={locForm.aisleCode} onChange={(e) => setLocForm({ ...locForm, aisleCode: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Rack" value={locForm.rackCode} onChange={(e) => setLocForm({ ...locForm, rackCode: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Shelf" value={locForm.shelfCode} onChange={(e) => setLocForm({ ...locForm, shelfCode: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Bin" value={locForm.binCode} onChange={(e) => setLocForm({ ...locForm, binCode: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input type="number" placeholder="Max Capacity" value={locForm.maxCapacity} onChange={(e) => setLocForm({ ...locForm, maxCapacity: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
            </div>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setLocOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Create Bin</button>
            </div>
          </form>
        </div>
      )}

      {putOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={doPutAway} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Assign Fabric Roll to Warehouse Bin</h3>
            <select value={putForm.rollId} onChange={(e) => setPutForm({ ...putForm, rollId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {rolls.map((r) => <option key={r.id} value={r.id}>{r.rollCode} ({r.currentLength} {r.uom} • {r.shadeCode})</option>)}
            </select>
            <select value={putForm.locationId} onChange={(e) => setPutForm({ ...putForm, locationId: Number(e.target.value) })} className="w-full border rounded-xl px-3 py-2">
              {locations.map((l) => <option key={l.id} value={l.id}>{l.locationCode} ({l.locationType})</option>)}
            </select>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setPutOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-emerald-600 text-white font-semibold">Confirm Put-Away</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
