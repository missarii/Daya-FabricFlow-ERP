import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';

export const CategoriesUomPage: React.FC = () => {
  const { data: categories = [] } = useQuery<any[]>({
    queryKey: ['categories'],
    queryFn: async () => (await api.get('/materials/categories')).data.data
  });
  const { data: uoms = [] } = useQuery<any[]>({
    queryKey: ['uoms'],
    queryFn: async () => (await api.get('/materials/uoms')).data.data
  });
  const { data: conversions = [] } = useQuery<any[]>({
    queryKey: ['conversions'],
    queryFn: async () => (await api.get('/materials/conversions')).data.data
  });

  return (
    <div className="space-y-6">
      <PageHeader title="Categories & Units of Measurement" subtitle="12 standard apparel material categories and unit conversion rules" />
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm">
          <h3 className="text-sm font-bold mb-3">Material Categories ({categories.length})</h3>
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b text-slate-400 text-left">
                <th className="py-2">Code</th><th className="py-2">Category Name</th><th className="py-2">Type</th><th className="py-2">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {categories.map((c) => (
                <tr key={c.id}>
                  <td className="py-2.5 font-mono font-bold">{c.code}</td>
                  <td className="py-2.5 font-semibold">{c.name}</td>
                  <td className="py-2.5 text-slate-500">{c.fabric ? 'Fabric' : 'Trim / Accessory'}</td>
                  <td className="py-2.5"><StatusBadge status={c.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="space-y-6">
          <div className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm">
            <h3 className="text-sm font-bold mb-3">Units of Measurement</h3>
            <div className="grid grid-cols-2 gap-2 text-xs">
              {uoms.map((u) => (
                <div key={u.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 flex items-center justify-between">
                  <div>
                    <span className="font-mono font-bold text-blue-700">{u.code}</span>
                    <span className="ml-2 text-slate-700">{u.name}</span>
                  </div>
                  <span className="text-[10px] font-semibold text-slate-400">{u.type}</span>
                </div>
              ))}
            </div>
          </div>

          <div className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm">
            <h3 className="text-sm font-bold mb-3">Conversion Matrix</h3>
            <table className="w-full text-xs">
              <thead><tr className="border-b text-slate-400 text-left"><th className="py-2">From</th><th className="py-2">To</th><th className="py-2 text-right">Multiplier</th></tr></thead>
              <tbody className="divide-y">
                {conversions.map((cv) => (
                  <tr key={cv.id}><td className="py-2 font-mono font-bold">{cv.fromUom}</td><td className="py-2 font-mono">{cv.toUom}</td><td className="py-2 text-right font-mono">{cv.factor}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
};
import React from 'react';
export default function CategoriesUomPage() {
  return null;
}
import React from 'react';
export default function CategoriesUomPage() {
  return null;
}
import React from 'react';
export default function CategoriesUomPage() {
  return null;
}
import React from 'react';
export default function CategoriesUomPage() {
  return null;
}
import React from 'react';
export default function CategoriesUomPage() {
  return null;
}
import React from 'react';
export default function CategoriesUomPage() {
  return null;
}
