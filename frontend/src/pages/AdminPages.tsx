import React, { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, ShieldCheck } from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../hooks/useAuth';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';

export const UsersRolesPage: React.FC = () => {
  const qc = useQueryClient();
  const { user: currentUser, refreshProfile } = useAuth();
  const [open, setOpen] = useState(false);
  const [mfaInfo, setMfaInfo] = useState('');
  const [form, setForm] = useState({ username: '', email: '', password: 'Daya@2026!', fullName: '', department: 'Warehouse', roleCode: 'WAREHOUSE_OFFICER' });

  const { data: users = [] } = useQuery<any[]>({ queryKey: ['admin-users'], queryFn: async () => (await api.get('/admin/users')).data.data });
  const { data: roles = [] } = useQuery<any[]>({ queryKey: ['admin-roles'], queryFn: async () => (await api.get('/admin/roles')).data.data });

  const createUser = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.post('/admin/users', { ...form, roleCodes: [form.roleCode] });
    setOpen(false);
    qc.invalidateQueries({ queryKey: ['admin-users'] });
  };

  const toggleMfa = async () => {
    const next = !currentUser?.mfaEnabled;
    const res = await api.post(`/auth/mfa/toggle?enable=${next}`);
    await refreshProfile();
    setMfaInfo(next ? `MFA Enabled! Demo PIN: ${res.data.data.verificationPin}` : 'MFA Disabled');
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Users, Roles & MFA Security"
        subtitle="10-role RBAC permission matrix, user provisioning & Multi-Factor Authentication"
        actions={
          <>
            <button onClick={toggleMfa} className="px-3.5 py-2 rounded-xl bg-white border text-xs font-semibold flex items-center gap-1.5">
              <ShieldCheck className="w-4 h-4 text-emerald-600" /> {currentUser?.mfaEnabled ? 'Disable My MFA' : 'Enable My MFA'}
            </button>
            <button onClick={() => setOpen(true)} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-semibold flex items-center gap-1.5">
              <Plus className="w-4 h-4" /> Create User
            </button>
          </>
        }
      />

      {mfaInfo && <div className="p-3 rounded-xl bg-emerald-50 border border-emerald-200 text-emerald-800 text-xs font-semibold">{mfaInfo}</div>}

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Username</th><th className="py-2.5">Full Name</th><th className="py-2.5">Department</th>
              <th className="py-2.5">Roles</th><th className="py-2.5">MFA</th><th className="py-2.5">Status</th><th className="py-2.5 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {users.map((u) => (
              <tr key={u.id}>
                <td className="py-3 font-mono font-bold text-slate-900">{u.username}</td>
                <td className="py-3"><div>{u.fullName}</div><div className="text-[11px] text-slate-400">{u.email}</div></td>
                <td className="py-3">{u.department}</td>
                <td className="py-3">{u.roles?.map((r: any) => <span key={r.id} className="px-2 py-0.5 rounded bg-blue-50 text-blue-700 font-semibold text-[10px] mr-1">{r.code}</span>)}</td>
                <td className="py-3">{u.mfaEnabled ? 'ON' : 'OFF'}</td>
                <td className="py-3"><StatusBadge status={u.status} /></td>
                <td className="py-3 text-right">
                  <button
                    onClick={async () => { await api.patch(`/admin/users/${u.id}/status?status=${u.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}`); qc.invalidateQueries({ queryKey: ['admin-users'] }); }}
                    className="px-2.5 py-1 rounded-lg bg-slate-100 text-slate-700 font-semibold"
                  >
                    {u.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <form onSubmit={createUser} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-3 text-xs">
            <h3 className="text-base font-bold">Provision New ERP User</h3>
            <input required placeholder="Username" value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <input required placeholder="Full Name" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <input required type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <input required placeholder="Department" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} className="w-full border rounded-xl px-3 py-2" />
            <select value={form.roleCode} onChange={(e) => setForm({ ...form, roleCode: e.target.value })} className="w-full border rounded-xl px-3 py-2">
              {roles.map((r) => <option key={r.id} value={r.code}>{r.name}</option>)}
            </select>
            <div className="flex justify-end gap-2 pt-2">
              <button type="button" onClick={() => setOpen(false)} className="px-4 py-2 rounded-xl border font-semibold">Cancel</button>
              <button type="submit" className="px-4 py-2 rounded-xl bg-blue-600 text-white font-semibold">Create User</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};

export const AuditLogsPage: React.FC = () => {
  const { data: page } = useQuery<any>({ queryKey: ['audit-logs'], queryFn: async () => (await api.get('/admin/audit-logs?size=50')).data.data });
  const { data: logins = [] } = useQuery<any[]>({ queryKey: ['login-history'], queryFn: async () => (await api.get('/admin/login-history')).data.data });

  return (
    <div className="space-y-6">
      <PageHeader title="Audit Trail & Login History" subtitle="Immutable transaction logs, correlation IDs, previous/new values & authentication monitoring" />
      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <h3 className="text-sm font-bold mb-3">System Audit Logs</h3>
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2">User</th><th className="py-2">Action</th><th className="py-2">Entity</th>
              <th className="py-2">Previous</th><th className="py-2">New Value</th><th className="py-2">Correlation ID</th><th className="py-2">Timestamp</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {(page?.content || []).map((a: any) => (
              <tr key={a.id}>
                <td className="py-2.5 font-semibold">{a.username || a.userId || 'system'}</td>
                <td className="py-2.5"><StatusBadge status={a.action} /></td>
                <td className="py-2.5 font-mono">{a.entityType} #{a.entityId}</td>
                <td className="py-2.5 text-slate-400">{a.previousValue || '-'}</td>
                <td className="py-2.5 text-slate-800 font-medium">{a.newValue || '-'}</td>
                <td className="py-2.5 font-mono text-slate-400">{a.correlationId || '-'}</td>
                <td className="py-2.5 text-slate-400">{new Date(a.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <h3 className="text-sm font-bold mb-3">Recent Login Events</h3>
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2">Username</th><th className="py-2">Event</th><th className="py-2">IP Address</th><th className="py-2">Reason</th><th className="py-2">Time</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {logins.slice(0, 15).map((l) => (
              <tr key={l.id}>
                <td className="py-2 font-mono font-bold">{l.username}</td>
                <td className="py-2"><StatusBadge status={l.success ? 'ACTIVE' : 'REJECTED'} /> <span className="ml-1">{l.eventType}</span></td>
                <td className="py-2 font-mono">{l.ipAddress}</td>
                <td className="py-2 text-slate-500">{l.failureReason || '-'}</td>
                <td className="py-2 text-slate-400">{new Date(l.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export const SettingsPage: React.FC = () => {
  const qc = useQueryClient();
  const { data: settings = [] } = useQuery<any[]>({ queryKey: ['settings'], queryFn: async () => (await api.get('/admin/settings')).data.data });
  const [edits, setEdits] = useState<Record<string, string>>({});

  const save = async (key: string, value: string) => {
    await api.put('/admin/settings', { key, value });
    qc.invalidateQueries({ queryKey: ['settings'] });
  };

  return (
    <div className="space-y-6">
      <PageHeader title="System Parameters & Policies" subtitle="Configure over-delivery tolerances, currencies, lockout thresholds & QA enforcement" />
      <div className="bg-white rounded-2xl border p-5 shadow-sm space-y-3">
        {settings.map((s) => {
          const val = edits[s.key] ?? s.value;
          return (
            <div key={s.key} className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 p-3 rounded-xl bg-slate-50 border border-slate-100 text-xs">
              <div>
                <div className="font-mono font-bold text-slate-900">{s.key} <span className="ml-2 px-2 py-0.5 rounded bg-blue-100 text-blue-700 text-[10px]">{s.group}</span></div>
                <div className="text-slate-500 mt-0.5">{s.description}</div>
              </div>
              <div className="flex items-center gap-2">
                <input value={val} onChange={(e) => setEdits({ ...edits, [s.key]: e.target.value })} className="border rounded-xl px-3 py-1.5 w-36 bg-white font-mono" />
                <button onClick={() => save(s.key, val)} className="px-3 py-1.5 rounded-xl bg-blue-600 text-white font-semibold">Save</button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
import React from 'react';
export default function AdminPages() {
  return null;
}
