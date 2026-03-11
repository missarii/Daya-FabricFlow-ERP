import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Search, Calculator } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Material, MaterialCategory } from '../types/erp';

export const MaterialsPage: React.FC = () => {
  const qc = useQueryClient();
  const [search, setSearch] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [convOpen, setConvOpen] = useState(false);
  const [conv, setConv] = useState({ qty: 100, from: 'M', to: 'YD', result: '' });
  const [form, setForm] = useState({
    materialCode: '', materialName: '', categoryId: 1, composition: '100% Cotton',
    construction: 'Woven Twill', gsm: 180, fabricWidth: 58, color: 'Navy Blue',
    unitOfMeasure: 'M', standardPrice: 2.5, minStockQty: 500, safetyStock: 500,
    avgDailyUsage: 100, reorderLevel: 1500, rollTracked: true
  });

  const { data: materials = [] } = useQuery<Material[]>({
    queryKey: ['materials', search],
    queryFn: async () => (await api.get(`/materials${search ? `?q=${encodeURIComponent(search)}` : ''}`)).data.data
  });

  const { data: categories = [] } = useQuery<MaterialCategory[]>({
    queryKey: ['categories'],
    queryFn: async () => (await api.get('/materials/categories')).data.data
  });

  const catMap = Object.fromEntries(categories.map((c) => [c.id, c.name]));

  const createMaterial = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/materials', form);
    setModalOpen(false);
    qc.invalidateQueries({ queryKey: ['materials'] });
  };

  const runConvert = async () => {
    const res = await api.get(`/materials/convert?qty=${conv.qty}&from=${conv.from}&to=${conv.to}`);
    setConv({ ...conv, result: `${res.data.data.result} ${conv.to}` });
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Fabric & Raw Material Catalogue"
        subtitle="Master specifications (GSM, width, composition, color, reorder thresholds & UOM rules)"
        actions={
          <>
            <button onClick={() => setConvOpen(true)} className="px-3.5 py-2 rounded-xl border bg-white text-xs font-semibold flex items-center gap-1.5">
              <Calculator className="w-4 h-4 text-blue-600" /> UOM Converter
            </button>
            <button onClick={() => setModalOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5 shadow-sm">
              <Plus className="w-4 h-4" /> Add Material
            </button>
          </>
        }
      />

      <div className="bg-white rounded-2xl border border-slate-200/80 p-4 shadow-sm">
        <div className="relative max-w-sm mb-4">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search material code or name..."
            className="w-full pl-9 pr-4 py-2 text-xs border border-slate-200 rounded-xl"
          />
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 text-left">
                <th className="py-2.5 px-2 font-semibold">Code</th>
                <th className="py-2.5 px-2 font-semibold">Material &amp; Composition</th>
                <th className="py-2.5 px-2 font-semibold">Category</th>
                <th className="py-2.5 px-2 font-semibold">GSM / Width</th>
                <th className="py-2.5 px-2 font-semibold">Color</th>
                <th className="py-2.5 px-2 font-semibold text-right">Std Price</th>
                <th className="py-2.5 px-2 font-semibold text-right">Reorder Pt</th>
                <th className="py-2.5 px-2 font-semibold">Tracking</th>
                <th className="py-2.5 px-2 font-semibold">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {materials.map((m) => (
                <tr key={m.id} className="hover:bg-slate-50">
                  <td className="py-3 px-2 font-mono font-bold text-blue-700">{m.materialCode}</td>
                  <td className="py-3 px-2">
                    <div className="font-semibold text-slate-900">{m.materialName}</div>
                    <div className="text-[11px] text-slate-400">{m.composition || m.construction || '-'}</div>
                  </td>
                  <td className="py-3 px-2 text-slate-600">{catMap[m.categoryId] || m.categoryId}</td>
                  <td className="py-3 px-2 font-mono text-slate-600">
                    {m.gsm ? `${m.gsm} GSM / ${m.fabricWidth}"` : '-'}
                  </td>
                  <td className="py-3 px-2 text-slate-700">{m.color || '-'}</td>
                  <td className="py-3 px-2 text-right font-mono font-semibold">${m.standardPrice} / {m.unitOfMeasure}</td>
                  <td className="py-3 px-2 text-right font-mono">{m.reorderLevel} {m.unitOfMeasure}</td>
                  <td className="py-3 px-2">
                    <span className="px-2 py-0.5 rounded-md bg-slate-100 text-slate-700 text-[10px] font-semibold">
                      {m.rollTracked ? 'ROLL TRACKED' : 'BULK QTY'}
                    </span>
                  </td>
                  <td className="py-3 px-2"><StatusBadge status={m.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {modalOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createMaterial} className="bg-white rounded-2xl max-w-xl w-full p-6 space-y-4 shadow-xl">
            <h3 className="text-lg font-bold text-slate-900">Create Material SKU</h3>
            <div className="grid grid-cols-2 gap-3 text-xs">
              <input required placeholder="Material Code (e.g. FAB-COT-009)" value={form.materialCode} onChange={(e) => setForm({ ...form, materialCode: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input required placeholder="Material Name" value={form.materialName} onChange={(e) => setForm({ ...form, materialName: e.target.value })} className="border rounded-xl px-3 py-2" />
              <select value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: Number(e.target.value) })} className="border rounded-xl px-3 py-2">
                {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
              <input placeholder="Composition" value={form.composition} onChange={(e) => setForm({ ...form, composition: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input type="number" placeholder="GSM" value={form.gsm} onChange={(e) => setForm({ ...form, gsm: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
              <input type="number" placeholder="Width (inches)" value={form.fabricWidth} onChange={(e) => setForm({ ...form, fabricWidth: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Color" value={form.color} onChange={(e) => setForm({ ...form, color: e.target.value })} className="border rounded-xl px-3 py-2" />
              <select value={form.unitOfMeasure} onChange={(e) => setForm({ ...form, unitOfMeasure: e.target.value })} className="border rounded-xl px-3 py-2">
                <option value="M">Metres (M)</option>
                <option value="YD">Yards (YD)</option>
                <option value="KG">Kilograms (KG)</option>
                <option value="PCS">Pieces (PCS)</option>
              </select>
              <input type="number" step="0.01" placeholder="Standard Price ($)" value={form.standardPrice} onChange={(e) => setForm({ ...form, standardPrice: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
              <input type="number" placeholder="Reorder Level" value={form.reorderLevel} onChange={(e) => setForm({ ...form, reorderLevel: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
            </div>
            <label className="flex items-center gap-2 text-xs font-medium">
              <input type="checkbox" checked={form.rollTracked} onChange={(e) => setForm({ ...form, rollTracked: e.target.checked })} />
              Track individual physical fabric rolls &amp; dye shades
            </label>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 rounded-xl border text-xs font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold">Create Material</button>
            </div>
          </form>
        </div>
      )}

      {convOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 space-y-4 shadow-xl">
            <h3 className="text-base font-bold text-slate-900">Unit of Measure Converter</h3>
            <div className="grid grid-cols-3 gap-2 text-xs">
              <input type="number" value={conv.qty} onChange={(e) => setConv({ ...conv, qty: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
              <select value={conv.from} onChange={(e) => setConv({ ...conv, from: e.target.value })} className="border rounded-xl px-3 py-2">
                <option value="M">M</option><option value="YD">YD</option><option value="KG">KG</option><option value="G">G</option>
              </select>
              <select value={conv.to} onChange={(e) => setConv({ ...conv, to: e.target.value })} className="border rounded-xl px-3 py-2">
                <option value="YD">YD</option><option value="M">M</option><option value="G">G</option><option value="KG">KG</option>
              </select>
            </div>
            {conv.result && <div className="p-3 bg-blue-50 text-blue-800 rounded-xl text-sm font-bold text-center">{conv.qty} {conv.from} = {conv.result}</div>}
            <div className="flex justify-end gap-2">
              <button onClick={() => setConvOpen(false)} className="px-4 py-2 rounded-xl border text-xs font-semibold">Close</button>
              <button onClick={runConvert} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold">Convert</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
