import React from 'react';

const STATUS_STYLES: Record<string, string> = {
  ACTIVE: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  APPROVED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  ACCEPTED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  AVAILABLE: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  HEALTHY: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  CONFIRMED: 'bg-blue-50 text-blue-700 border-blue-200',
  COMPLETED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  RECEIVED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  CLOSED: 'bg-slate-100 text-slate-700 border-slate-200',
  IN_PROGRESS: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  IN_TRANSIT: 'bg-sky-50 text-sky-700 border-sky-200',
  MATERIALS_RESERVED: 'bg-violet-50 text-violet-700 border-violet-200',
  RESERVED: 'bg-violet-50 text-violet-700 border-violet-200',
  PARTIALLY_RESERVED: 'bg-purple-50 text-purple-700 border-purple-200',
  PARTIALLY_RECEIVED: 'bg-cyan-50 text-cyan-700 border-cyan-200',
  PARTIALLY_ACCEPTED: 'bg-teal-50 text-teal-700 border-teal-200',
  CONDITIONAL_ACCEPTANCE: 'bg-amber-50 text-amber-700 border-amber-200',
  PENDING: 'bg-amber-50 text-amber-700 border-amber-200',
  PENDING_APPROVAL: 'bg-amber-50 text-amber-700 border-amber-200',
  PENDING_INSPECTION: 'bg-amber-50 text-amber-700 border-amber-200',
  SUBMITTED: 'bg-sky-50 text-sky-700 border-sky-200',
  DRAFT: 'bg-slate-100 text-slate-600 border-slate-200',
  PLANNED: 'bg-slate-100 text-slate-700 border-slate-200',
  LOW_STOCK: 'bg-amber-50 text-amber-700 border-amber-200',
  HIGH: 'bg-orange-50 text-orange-700 border-orange-200',
  CRITICAL: 'bg-rose-50 text-rose-700 border-rose-200',
  REJECTED: 'bg-rose-50 text-rose-700 border-rose-200',
  QUARANTINED: 'bg-rose-50 text-rose-700 border-rose-200',
  CANCELLED: 'bg-rose-50 text-rose-700 border-rose-200',
  OPEN: 'bg-amber-50 text-amber-700 border-amber-200'
};

export const StatusBadge: React.FC<{ status?: string | null }> = ({ status }) => {
  const s = (status || 'UNKNOWN').toUpperCase();
  const cls = STATUS_STYLES[s] || 'bg-slate-100 text-slate-700 border-slate-200';
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border ${cls}`}>
      {s.replace(/_/g, ' ')}
    </span>
  );
};
