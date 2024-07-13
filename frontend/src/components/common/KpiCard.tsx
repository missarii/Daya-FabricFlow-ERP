import React from 'react';

interface KpiCardProps {
  title: string;
  value: string | number;
  subtitle?: string;
  icon: React.ReactNode;
  accent?: 'blue' | 'emerald' | 'violet' | 'amber' | 'rose' | 'indigo';
}

const ACCENTS: Record<string, { bar: string; iconBg: string; glow: string }> = {
  blue: {
    bar: 'from-blue-500 to-indigo-600',
    iconBg: 'text-blue-600 bg-blue-500/10 ring-blue-500/20',
    glow: 'bg-blue-500/10'
  },
  emerald: {
    bar: 'from-emerald-500 to-teal-600',
    iconBg: 'text-emerald-600 bg-emerald-500/10 ring-emerald-500/20',
    glow: 'bg-emerald-500/10'
  },
  violet: {
    bar: 'from-violet-500 to-purple-600',
    iconBg: 'text-violet-600 bg-violet-500/10 ring-violet-500/20',
    glow: 'bg-violet-500/10'
  },
  amber: {
    bar: 'from-amber-500 to-orange-600',
    iconBg: 'text-amber-600 bg-amber-500/10 ring-amber-500/20',
    glow: 'bg-amber-500/10'
  },
  rose: {
    bar: 'from-rose-500 to-pink-600',
    iconBg: 'text-rose-600 bg-rose-500/10 ring-rose-500/20',
    glow: 'bg-rose-500/10'
  },
  indigo: {
    bar: 'from-indigo-500 to-blue-700',
    iconBg: 'text-indigo-600 bg-indigo-500/10 ring-indigo-500/20',
    glow: 'bg-indigo-500/10'
  }
};

export const KpiCard: React.FC<KpiCardProps> = ({ title, value, subtitle, icon, accent = 'blue' }) => {
  const theme = ACCENTS[accent] || ACCENTS.blue;
  return (
    <div className="group relative h-full overflow-hidden bg-white/85 backdrop-blur-xl rounded-2xl border border-slate-200/80 p-5 shadow-[0_6px_24px_-6px_rgba(15,23,42,0.06)] hover:shadow-[0_14px_32px_-8px_rgba(37,99,235,0.16)] hover:-translate-y-0.5 transition-all duration-200">
      <div className={`absolute inset-x-0 top-0 h-1 bg-gradient-to-r ${theme.bar} opacity-85`} />
      <div className={`pointer-events-none absolute -right-6 -bottom-6 w-20 h-20 rounded-full blur-2xl ${theme.glow} opacity-60 group-hover:opacity-100 transition-opacity`} />
      <div className="relative flex items-start justify-between gap-3">
        <div className="min-w-0">
          <p className="text-[11px] font-bold uppercase tracking-wider text-slate-400 truncate">{title}</p>
          <p className="text-2xl font-extrabold text-slate-900 mt-1.5 tracking-tight tabular-nums">{value}</p>
          {subtitle && <p className="text-xs text-slate-500 mt-1.5 truncate">{subtitle}</p>}
        </div>
        <div className={`w-11 h-11 shrink-0 rounded-xl ring-1 flex items-center justify-center ${theme.iconBg}`}>
          {icon}
        </div>
      </div>
    </div>
  );
};
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';

export default function KpiCard() {
  return null;
}
import React from 'react';
export default function KpiCard() {
  return null;
}
import React from 'react';
export default function KpiCard() {
  return null;
}
import React from 'react';
export default function KpiCard() {
  return null;
}
import React from 'react';
export default function KpiCard() {
  return null;
}
import React from 'react';
export default function KpiCard() {
  return null;
}
import React from 'react';
export default function KpiCard() {
  return null;
}
