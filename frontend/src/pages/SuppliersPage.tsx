import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Search, CheckCircle2, Ban, Eye } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { Supplier } from '../types/erp';

export const SuppliersPage: React.FC = () => {
  const qc = useQueryClient();
  const [search, setSearch] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [detail, setDetail] = useState<any>(null);
  const [err, setErr] = useState('');
  const [form, setForm] = useState({
    supplierCode: '', companyName: '', country: 'Sri Lanka', city: '',
    contactPerson: '', email: '', telephone: '', paymentTerms: 'NET_30',
    currency: 'USD', supplierCategory: 'Woven & Cotton Fabrics', leadTimeDays: 14,
    registrationNumber: '', taxId: '', address: ''
  });

  const { data: suppliers = [] } = useQuery<Supplier[]>({
    queryKey: ['suppliers', search],
    queryFn: async () => (await api.get(`/suppliers${search ? `?q=${encodeURIComponent(search)}` : ''}`)).data.data
  });

  const createSupplier = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr('');
    try {
      await api.post('/suppliers', form);
      setModalOpen(false);
      qc.invalidateQueries({ queryKey: ['suppliers'] });
    } catch (ex: any) {
      setErr(ex.response?.data?.message || 'Failed to create supplier');
    }
  };

  const updateApproval = async (id: number, approvalStatus: string) => {
    await api.patch(`/suppliers/${id}/status?approvalStatus=${approvalStatus}`);
    qc.invalidateQueries({ queryKey: ['suppliers'] });
  };

  const openDetail = async (id: number) => {
    const res = await api.get(`/suppliers/${id}`);
    setDetail(res.data.data);
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Supplier Management"
        subtitle="Centralized vendor registry, approval workflows, and delivery/quality performance indicators"
        actions={
          <button
            onClick={() => setModalOpen(true)}
            className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold hover:bg-blue-700 flex items-center gap-1.5 shadow-sm"
          >
            <Plus className="w-4 h-4" /> Register Supplier
          </button>
        }
      />

      <div className="bg-white rounded-2xl border border-slate-200/80 p-4 shadow-sm">
        <div className="relative max-w-sm mb-4">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search by supplier name or code..."
            className="w-full pl-9 pr-4 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 text-left">
                <th className="py-2.5 px-2 font-semibold">Code</th>
                <th className="py-2.5 px-2 font-semibold">Company Name</th>
                <th className="py-2.5 px-2 font-semibold">Category</th>
                <th className="py-2.5 px-2 font-semibold">Country</th>
                <th className="py-2.5 px-2 font-semibold">Terms / Currency</th>
                <th className="py-2.5 px-2 font-semibold">Lead Time</th>
                <th className="py-2.5 px-2 font-semibold">Approval</th>
                <th className="py-2.5 px-2 font-semibold text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {suppliers.map((s) => (
                <tr key={s.id} className="hover:bg-slate-50">
                  <td className="py-3 px-2 font-mono font-bold text-slate-800">{s.supplierCode}</td>
                  <td className="py-3 px-2 font-semibold text-slate-900">
                    <div>{s.companyName}</div>
                    <div className="text-[11px] text-slate-400">{s.contactPerson} • {s.email}</div>
                  </td>
                  <td className="py-3 px-2 text-slate-600">{s.supplierCategory}</td>
                  <td className="py-3 px-2 text-slate-600">{s.country}</td>
                  <td className="py-3 px-2 text-slate-600">{s.paymentTerms} ({s.currency})</td>
                  <td className="py-3 px-2 font-mono">{s.leadTimeDays} days</td>
                  <td className="py-3 px-2"><StatusBadge status={s.approvalStatus} /></td>
                  <td className="py-3 px-2 text-right space-x-1.5">
                    <button onClick={() => openDetail(s.id)} className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-600" title="View KPIs">
                      <Eye className="w-4 h-4 inline" />
                    </button>
                    {s.approvalStatus !== 'APPROVED' && (
                      <button onClick={() => updateApproval(s.id, 'APPROVED')} className="p-1.5 rounded-lg hover:bg-emerald-50 text-emerald-600" title="Approve">
                        <CheckCircle2 className="w-4 h-4 inline" />
                      </button>
                    )}
                    {s.approvalStatus === 'APPROVED' && (
                      <button onClick={() => updateApproval(s.id, 'SUSPENDED')} className="p-1.5 rounded-lg hover:bg-rose-50 text-rose-600" title="Suspend">
                        <Ban className="w-4 h-4 inline" />
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Create Modal */}
      {modalOpen && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createSupplier} className="bg-white rounded-2xl max-w-xl w-full p-6 space-y-4 shadow-xl">
            <h3 className="text-lg font-bold text-slate-900">Register New Supplier</h3>
            {err && <div className="p-2.5 bg-rose-50 text-rose-700 text-xs rounded-xl">{err}</div>}
            <div className="grid grid-cols-2 gap-3 text-xs">
              <input required placeholder="Supplier Code (e.g. SUP-004)" value={form.supplierCode} onChange={(e) => setForm({ ...form, supplierCode: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input required placeholder="Company Name" value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input required placeholder="Country" value={form.country} onChange={(e) => setForm({ ...form, country: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="City" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input required placeholder="Category (e.g. Cotton Fabrics)" value={form.supplierCategory} onChange={(e) => setForm({ ...form, supplierCategory: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Contact Person" value={form.contactPerson} onChange={(e) => setForm({ ...form, contactPerson: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Telephone" value={form.telephone} onChange={(e) => setForm({ ...form, telephone: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input placeholder="Currency (USD/LKR)" value={form.currency} onChange={(e) => setForm({ ...form, currency: e.target.value })} className="border rounded-xl px-3 py-2" />
              <input type="number" placeholder="Lead Time (Days)" value={form.leadTimeDays} onChange={(e) => setForm({ ...form, leadTimeDays: Number(e.target.value) })} className="border rounded-xl px-3 py-2" />
            </div>
            <div className="flex justify-end gap-2 pt-2">
              <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 rounded-xl border text-xs font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold">Save Supplier</button>
            </div>
          </form>
        </div>
      )}

      {/* Detail KPI Modal */}
      {detail && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-xl">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="text-lg font-bold text-slate-900">{detail.supplier.companyName}</h3>
                <p className="text-xs text-slate-500">{detail.supplier.supplierCode} • {detail.supplier.country}</p>
              </div>
              <StatusBadge status={detail.supplier.approvalStatus} />
            </div>
            <div className="grid grid-cols-2 gap-3 text-xs">
              <div className="p-3 rounded-xl bg-slate-50">
                <div className="text-slate-400">On-Time Delivery</div>
                <div className="text-lg font-bold text-emerald-600">{detail.performance.onTimeDeliveryPct}%</div>
              </div>
              <div className="p-3 rounded-xl bg-slate-50">
                <div className="text-slate-400">Defect Rate</div>
                <div className="text-lg font-bold text-rose-600">{detail.performance.defectPct}%</div>
              </div>
              <div className="p-3 rounded-xl bg-slate-50">
                <div className="text-slate-400">Total Purchase Volume</div>
                <div className="text-lg font-bold text-slate-900">${Number(detail.performance.totalPurchaseVolume).toLocaleString()}</div>
              </div>
              <div className="p-3 rounded-xl bg-slate-50">
                <div className="text-slate-400">Total Orders</div>
                <div className="text-lg font-bold text-slate-900">{detail.performance.totalOrders}</div>
              </div>
            </div>
            <div className="flex justify-end">
              <button onClick={() => setDetail(null)} className="px-4 py-2 rounded-xl bg-slate-900 text-white text-xs font-semibold">Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
