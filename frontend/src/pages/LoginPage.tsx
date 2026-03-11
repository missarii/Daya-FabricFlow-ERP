import React, { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Sparkles, Lock, User, ShieldCheck, ArrowRight, KeyRound,
  Briefcase, ChevronDown, Check, Eye, EyeOff, Shield, Building,
  ShoppingCart, Warehouse, ClipboardCheck, Factory, CreditCard, FileSearch,
  LogIn, ArrowLeft
} from 'lucide-react';
import { useAuth } from '../hooks/useAuth';
import { api } from '../api/client';

interface DemoRole {
  label: string;
  username: string;
  department: string;
  badgeColor: string;
  icon: React.ReactNode;
}

const DEMO_ROLES: DemoRole[] = [
  {
    label: 'System Admin',
    username: 'admin',
    department: 'IT & ERP Administration',
    badgeColor: 'from-blue-500 to-indigo-500',
    icon: <Shield className="w-4 h-4 text-blue-300" />
  },
  {
    label: 'ERP Manager',
    username: 'erp.manager',
    department: 'Enterprise Operations',
    badgeColor: 'from-indigo-500 to-violet-500',
    icon: <Building className="w-4 h-4 text-indigo-300" />
  },
  {
    label: 'Procurement Mgr',
    username: 'proc.manager',
    department: 'Procurement & Sourcing',
    badgeColor: 'from-amber-500 to-orange-500',
    icon: <ShoppingCart className="w-4 h-4 text-amber-300" />
  },
  {
    label: 'Procurement Officer',
    username: 'proc.officer',
    department: 'Procurement & Sourcing',
    badgeColor: 'from-orange-500 to-amber-500',
    icon: <ShoppingCart className="w-4 h-4 text-orange-300" />
  },
  {
    label: 'Warehouse Mgr',
    username: 'wh.manager',
    department: 'Warehouse Operations',
    badgeColor: 'from-emerald-500 to-teal-500',
    icon: <Warehouse className="w-4 h-4 text-emerald-300" />
  },
  {
    label: 'Warehouse Officer',
    username: 'wh.officer',
    department: 'Warehouse Operations',
    badgeColor: 'from-teal-500 to-cyan-500',
    icon: <Warehouse className="w-4 h-4 text-teal-300" />
  },
  {
    label: 'Quality Inspector',
    username: 'qa.inspector',
    department: 'Quality Assurance',
    badgeColor: 'from-rose-500 to-pink-500',
    icon: <ClipboardCheck className="w-4 h-4 text-rose-300" />
  },
  {
    label: 'Production Mgr',
    username: 'prod.manager',
    department: 'Production Planning',
    badgeColor: 'from-violet-500 to-purple-500',
    icon: <Factory className="w-4 h-4 text-violet-300" />
  },
  {
    label: 'Finance Officer',
    username: 'finance',
    department: 'Finance & Costing',
    badgeColor: 'from-sky-500 to-blue-500',
    icon: <CreditCard className="w-4 h-4 text-sky-300" />
  },
  {
    label: 'Auditor',
    username: 'auditor',
    department: 'Internal Audit',
    badgeColor: 'from-slate-400 to-slate-500',
    icon: <FileSearch className="w-4 h-4 text-slate-300" />
  }
];

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('Daya@2026!');
  const [showPassword, setShowPassword] = useState(false);
  const [roleMenuOpen, setRoleMenuOpen] = useState(false);
  const [mfaCode, setMfaCode] = useState('');
  const [showMfa, setShowMfa] = useState(false);
  const [forgotMode, setForgotMode] = useState(false);
  const [resetEmail, setResetEmail] = useState('');
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [loading, setLoading] = useState(false);

  const dropdownRef = useRef<HTMLDivElement>(null);
  const selectedRole = DEMO_ROLES.find((r) => r.username === username);

  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target as Node)) {
        setRoleMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const performLogin = async (targetUser: string, targetPass: string) => {
    setError('');
    setLoading(true);
    try {
      await login(targetUser, targetPass, mfaCode || undefined);
      navigate('/');
    } catch (err: any) {
      const msg = err.response?.data?.message || 'Login failed';
      if (msg.toLowerCase().includes('mfa')) {
        setShowMfa(true);
      }
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    await performLogin(username, password);
  };

  const handleSelectRole = (role: DemoRole) => {
    setUsername(role.username);
    setPassword('Daya@2026!');
    setError('');
    setRoleMenuOpen(false);
  };

  const handleForgot = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setInfo('');
    try {
      const res = await api.post('/auth/forgot-password', { email: resetEmail });
      setInfo(`Reset token generated: ${res.data.data.resetToken}`);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to process reset');
    }
  };

  return (
    <div
      className="min-h-screen w-full relative flex items-center justify-center p-4 sm:p-6 lg:p-10 bg-cover bg-center overflow-hidden"
      style={{ backgroundImage: `url('/images/auth-background.jpg')` }}
    >
      {/* Atmospheric Backdrop Overlay with Soft Ambient Lights for Glass Refraction */}
      <div className="absolute inset-0 bg-gradient-to-br from-slate-950/80 via-slate-900/65 to-indigo-950/75 backdrop-blur-[3px]" />
      <div className="pointer-events-none absolute -top-24 -left-24 w-96 h-96 rounded-full bg-blue-500/25 blur-3xl" />
      <div className="pointer-events-none absolute -bottom-28 right-10 w-[28rem] h-[28rem] rounded-full bg-indigo-500/25 blur-3xl" />
      <div className="pointer-events-none absolute top-1/3 left-1/2 -translate-x-1/2 w-80 h-80 rounded-full bg-cyan-400/15 blur-3xl" />

      <div className="relative z-10 w-full max-w-6xl grid lg:grid-cols-12 gap-8 lg:gap-10 items-center">
        {/* Left Branding Panel */}
        <div className="lg:col-span-6 text-white flex flex-col items-start text-left space-y-6">
          {/* Logo (Left) + Title (Right) on the Same Horizontal Line */}
          <div className="flex flex-row items-center gap-4 sm:gap-5 w-full max-w-xl">
            <div className="shrink-0 inline-flex items-center justify-center p-3 sm:p-3.5 rounded-2xl bg-white/[0.1] border border-white/25 backdrop-blur-xl shadow-[0_16px_40px_-10px_rgba(2,6,23,0.6)] ring-1 ring-inset ring-white/20">
              <img
                src="/images/logo.png"
                alt="Daya FabricFlow ERP"
                className="h-16 w-16 sm:h-20 sm:w-20 drop-shadow-[0_10px_25px_rgba(59,130,246,0.4)] object-contain"
                loading="lazy"
              />
            </div>

            <div className="min-w-0 flex flex-col">
              <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-blue-500/15 border border-blue-300/30 backdrop-blur-md text-blue-200 text-[11px] font-semibold mb-1.5">
                <Sparkles className="w-3.5 h-3.5 text-cyan-300 shrink-0" />
                <span className="truncate">Smart Fabric &amp; Inventory Management System</span>
              </div>

              <h1 className="text-3xl sm:text-4xl xl:text-[2.6rem] font-extrabold tracking-tight leading-[1.1]">
                Daya{' '}
                <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-300 via-cyan-200 to-indigo-300">
                  FabricFlow
                </span>{' '}
                ERP
              </h1>
            </div>
          </div>

          <p className="text-slate-200/85 text-sm leading-relaxed max-w-xl">
            End-to-end apparel supply chain intelligence — from supplier procurement, GRN roll barcoding,
            and QA inspection to shade-aware production allocation and Oracle-grade inventory ledger auditing.
          </p>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 w-full max-w-xl pt-1">
            {[
              ['Roll Traceability', 'Code-128 & QR Barcoding'],
              ['Ledger Integrity', 'Immutable Stock Audit'],
              ['Shade Allocation', 'Zero Shade-Mix Engine'],
              ['10 RBAC Roles', 'Granular Permissions']
            ].map(([title, desc]) => (
              <div
                key={title}
                className="p-3.5 rounded-2xl bg-white/[0.08] border border-white/15 backdrop-blur-xl ring-1 ring-inset ring-white/10 text-left hover:bg-white/[0.12] hover:border-white/25 transition-all"
              >
                <div className="text-xs font-bold text-white">{title}</div>
                <div className="text-[11px] text-slate-300/85 mt-0.5">{desc}</div>
              </div>
            ))}
          </div>
        </div>

        {/* Right Glassmorphism Auth Card */}
        <div className="lg:col-span-6 w-full max-w-lg mx-auto lg:max-w-none">
          <div className="relative rounded-3xl bg-gradient-to-br from-white/[0.14] via-white/[0.08] to-white/[0.04] backdrop-blur-2xl border border-white/25 shadow-[0_24px_80px_-12px_rgba(2,6,23,0.75)] ring-1 ring-inset ring-white/20 p-6 sm:p-8 lg:p-9 overflow-visible">
            {/* Specular Glass Top Edge Highlight */}
            <div className="pointer-events-none absolute inset-x-8 top-0 h-px bg-gradient-to-r from-transparent via-white/50 to-transparent" />
            {/* Subtle Inner Glass Glows */}
            <div className="pointer-events-none absolute inset-0 rounded-3xl overflow-hidden">
              <div className="absolute -top-16 -right-16 w-44 h-44 bg-blue-400/20 rounded-full blur-3xl" />
              <div className="absolute -bottom-20 -left-16 w-52 h-52 bg-indigo-400/15 rounded-full blur-3xl" />
            </div>

            <div className="relative z-10">
              {!forgotMode ? (
                <>
                  <div className="flex items-start justify-between gap-4 mb-6">
                    <div>
                      <h2 className="text-2xl font-bold text-white tracking-tight">
                        Sign in to ERP Workspace
                      </h2>
                      <p className="text-xs text-slate-300/85 mt-1">
                        Daya Apparel Export (Pvt) Ltd — Operational Console
                      </p>
                    </div>
                    <span className="shrink-0 inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-emerald-400/15 border border-emerald-300/30 text-[11px] font-semibold text-emerald-200 backdrop-blur-md">
                      <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                      Secure
                    </span>
                  </div>

                  {error && (
                    <div className="mb-4 p-3 rounded-2xl bg-rose-500/20 border border-rose-300/35 backdrop-blur-md text-xs font-medium text-rose-100">
                      {error}
                    </div>
                  )}

                  <form onSubmit={handleSubmit} className="space-y-4">
                    {/* Job Role Selector */}
                    <div ref={dropdownRef} className="relative">
                      <label className="block text-xs font-semibold text-slate-200 mb-1.5">
                        Select Job Role
                      </label>
                      <button
                        type="button"
                        aria-haspopup="listbox"
                        aria-expanded={roleMenuOpen}
                        onClick={() => setRoleMenuOpen((o) => !o)}
                        className="w-full flex items-center justify-between gap-3 px-3.5 py-2.5 rounded-2xl bg-white/[0.1] hover:bg-white/[0.15] border border-white/20 text-left transition-all focus:outline-none focus:ring-2 focus:ring-blue-400/50"
                      >
                        <div className="flex items-center gap-3 min-w-0">
                          <div
                            className={`w-8 h-8 rounded-xl bg-gradient-to-br ${
                              selectedRole?.badgeColor || 'from-slate-500 to-slate-600'
                            } bg-opacity-30 flex items-center justify-center shrink-0 border border-white/20 shadow-sm`}
                          >
                            {selectedRole ? (
                              selectedRole.icon
                            ) : (
                              <Briefcase className="w-4 h-4 text-slate-200" />
                            )}
                          </div>
                          <div className="min-w-0">
                            <div className="text-sm font-semibold text-white truncate">
                              {selectedRole ? selectedRole.label : 'Custom Credentials'}
                            </div>
                            <div className="text-[11px] text-slate-300/80 truncate">
                              {selectedRole
                                ? `${selectedRole.department} • @${selectedRole.username}`
                                : 'Choose a department role to auto-fill credentials'}
                            </div>
                          </div>
                        </div>
                        <ChevronDown
                          className={`w-4 h-4 text-slate-300 shrink-0 transition-transform duration-200 ${
                            roleMenuOpen ? 'rotate-180' : ''
                          }`}
                        />
                      </button>

                      {roleMenuOpen && (
                        <div
                          role="listbox"
                          aria-label="Job Roles"
                          className="absolute left-0 right-0 mt-2 max-h-64 overflow-y-auto scrollbar-thin rounded-2xl bg-slate-900/90 backdrop-blur-2xl border border-white/20 shadow-2xl p-1.5 z-50 space-y-0.5"
                        >
                          {DEMO_ROLES.map((role) => {
                            const isSelected = username === role.username;
                            return (
                              <button
                                key={role.username}
                                type="button"
                                role="option"
                                aria-selected={isSelected}
                                onClick={() => handleSelectRole(role)}
                                className={`w-full flex items-center justify-between gap-3 px-3 py-2 rounded-xl text-left transition-all ${
                                  isSelected
                                    ? 'bg-gradient-to-r from-blue-600/80 to-indigo-600/80 text-white border border-blue-400/40'
                                    : 'text-slate-200 hover:bg-white/10 border border-transparent'
                                }`}
                              >
                                <div className="flex items-center gap-2.5 min-w-0">
                                  <span className="w-7 h-7 rounded-lg bg-white/10 border border-white/15 flex items-center justify-center shrink-0">
                                    {role.icon}
                                  </span>
                                  <div className="min-w-0">
                                    <div className="text-xs font-semibold truncate">{role.label}</div>
                                    <div className="text-[10px] text-slate-300/80 truncate">
                                      {role.department}
                                    </div>
                                  </div>
                                </div>
                                <div className="flex items-center gap-2 shrink-0">
                                  <span className="text-[10px] font-mono text-slate-300/90 bg-white/10 px-2 py-0.5 rounded-md">
                                    @{role.username}
                                  </span>
                                  {isSelected && <Check className="w-3.5 h-3.5 text-blue-200" />}
                                </div>
                              </button>
                            );
                          })}
                        </div>
                      )}
                    </div>

                    {/* Username */}
                    <div>
                      <label htmlFor="erp-username" className="block text-xs font-semibold text-slate-200 mb-1.5">
                        Username
                      </label>
                      <div className="relative">
                        <User className="w-4 h-4 text-slate-300/75 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                        <input
                          id="erp-username"
                          value={username}
                          onChange={(e) => setUsername(e.target.value)}
                          required
                          className="w-full pl-10 pr-4 py-2.5 text-sm text-white bg-white/[0.08] border border-white/20 rounded-2xl focus:outline-none focus:bg-white/[0.13] focus:border-blue-400/70 focus:ring-2 focus:ring-blue-500/30 placeholder-slate-400 transition-all"
                          placeholder="Enter username"
                        />
                      </div>
                    </div>

                    {/* Password */}
                    <div>
                      <label htmlFor="erp-password" className="block text-xs font-semibold text-slate-200 mb-1.5">
                        Password
                      </label>
                      <div className="relative">
                        <Lock className="w-4 h-4 text-slate-300/75 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                        <input
                          id="erp-password"
                          type={showPassword ? 'text' : 'password'}
                          value={password}
                          onChange={(e) => setPassword(e.target.value)}
                          required
                          className="w-full pl-10 pr-11 py-2.5 text-sm text-white bg-white/[0.08] border border-white/20 rounded-2xl focus:outline-none focus:bg-white/[0.13] focus:border-blue-400/70 focus:ring-2 focus:ring-blue-500/30 placeholder-slate-400 transition-all"
                          placeholder="Enter password"
                        />
                        <button
                          type="button"
                          onClick={() => setShowPassword((s) => !s)}
                          aria-label={showPassword ? 'Hide password' : 'Show password'}
                          className="absolute right-3 top-1/2 -translate-y-1/2 p-1 rounded-lg text-slate-300/80 hover:text-white hover:bg-white/10 transition-colors"
                        >
                          {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                        </button>
                      </div>
                    </div>

                    {showMfa && (
                      <div>
                        <label htmlFor="erp-mfa" className="block text-xs font-semibold text-slate-200 mb-1.5">
                          MFA Verification Pin
                        </label>
                        <div className="relative">
                          <ShieldCheck className="w-4 h-4 text-slate-300/75 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                          <input
                            id="erp-mfa"
                            value={mfaCode}
                            onChange={(e) => setMfaCode(e.target.value)}
                            className="w-full pl-10 pr-4 py-2.5 text-sm text-white bg-white/[0.08] border border-white/20 rounded-2xl focus:outline-none focus:bg-white/[0.13] focus:border-blue-400/70 focus:ring-2 focus:ring-blue-500/30 placeholder-slate-400 transition-all"
                            placeholder="6-digit MFA PIN"
                          />
                        </div>
                      </div>
                    )}

                    <div className="flex items-center justify-between text-xs pt-0.5">
                      <span className="text-slate-300/75">
                        Demo password: <code className="font-mono text-slate-200">Daya@2026!</code>
                      </span>
                      <button
                        type="button"
                        onClick={() => {
                          setError('');
                          setInfo('');
                          setForgotMode(true);
                        }}
                        className="text-blue-300 font-semibold hover:text-blue-200 hover:underline transition-colors"
                      >
                        Forgot password?
                      </button>
                    </div>

                    {/* Login Actions */}
                    <div className="pt-1 flex flex-col sm:flex-row gap-2.5">
                      <button
                        type="submit"
                        disabled={loading}
                        className="flex-1 py-3 px-5 rounded-2xl bg-gradient-to-r from-blue-500 via-blue-600 to-indigo-600 hover:from-blue-600 hover:to-indigo-700 text-white font-semibold text-sm shadow-lg shadow-blue-600/30 border border-white/20 flex items-center justify-center gap-2 transition-all disabled:opacity-60"
                      >
                        <LogIn className="w-4 h-4" />
                        {loading
                          ? 'Authenticating...'
                          : selectedRole
                          ? `Login as ${selectedRole.label}`
                          : 'Sign In to ERP'}
                        <ArrowRight className="w-4 h-4" />
                      </button>
                    </div>
                  </form>

                  {/* Quick-Select Job Role Pills */}
                  <div className="mt-6 pt-5 border-t border-white/15">
                    <div className="flex items-center justify-between mb-3">
                      <span className="text-[11px] font-bold uppercase tracking-wider text-slate-300/90">
                        Quick Role Switch
                      </span>
                      <span className="text-[11px] text-slate-300/70">
                        Click a role to fill &amp; login
                      </span>
                    </div>
                    <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                      {DEMO_ROLES.slice(0, 6).map((role) => {
                        const active = username === role.username;
                        return (
                          <button
                            key={role.username}
                            type="button"
                            onClick={() => handleSelectRole(role)}
                            className={`flex items-center gap-2 px-3 py-2 rounded-xl text-[11px] font-medium border transition-all truncate ${
                              active
                                ? 'bg-gradient-to-r from-blue-500/80 to-indigo-600/80 text-white border-blue-300/50 shadow-md shadow-blue-500/25'
                                : 'bg-white/[0.06] text-slate-200/85 border-white/15 hover:bg-white/[0.14] hover:border-white/30'
                            }`}
                          >
                            <span className="shrink-0">{role.icon}</span>
                            <span className="truncate">{role.label}</span>
                          </button>
                        );
                      })}
                    </div>
                  </div>
                </>
              ) : (
                <form onSubmit={handleForgot} className="space-y-4">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2.5 text-white font-bold text-lg">
                      <div className="w-9 h-9 rounded-xl bg-blue-500/20 border border-blue-300/30 flex items-center justify-center">
                        <KeyRound className="w-4 h-4 text-blue-300" />
                      </div>
                      Password Reset Request
                    </div>
                  </div>
                  <p className="text-xs text-slate-300/85 leading-relaxed">
                    Enter your registered Daya FabricFlow email address to generate a temporary reset token.
                  </p>
                  {error && (
                    <div className="p-3 rounded-2xl bg-rose-500/20 border border-rose-300/35 text-xs text-rose-100">
                      {error}
                    </div>
                  )}
                  {info && (
                    <div className="p-3 rounded-2xl bg-emerald-500/20 border border-emerald-300/35 text-xs text-emerald-100 break-all">
                      {info}
                    </div>
                  )}
                  <div>
                    <label htmlFor="reset-email" className="block text-xs font-semibold text-slate-200 mb-1.5">
                      Registered Email
                    </label>
                    <input
                      id="reset-email"
                      type="email"
                      required
                      value={resetEmail}
                      onChange={(e) => setResetEmail(e.target.value)}
                      placeholder="e.g. admin@dayafabricflow.com"
                      className="w-full px-4 py-2.5 text-sm text-white bg-white/[0.08] border border-white/20 rounded-2xl focus:outline-none focus:bg-white/[0.13] focus:border-blue-400/70 focus:ring-2 focus:ring-blue-500/30 placeholder-slate-400 transition-all"
                    />
                  </div>
                  <div className="flex gap-2.5 pt-1">
                    <button
                      type="submit"
                      className="flex-1 py-2.5 px-4 rounded-2xl bg-gradient-to-r from-blue-500 to-indigo-600 hover:from-blue-600 hover:to-indigo-700 text-white text-sm font-semibold border border-white/20 shadow-lg shadow-blue-600/25 transition-all"
                    >
                      Generate Reset Token
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setError('');
                        setInfo('');
                        setForgotMode(false);
                      }}
                      className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-2xl bg-white/[0.08] hover:bg-white/[0.15] border border-white/20 text-sm font-semibold text-slate-200 transition-all"
                    >
                      <ArrowLeft className="w-4 h-4" />
                      Back
                    </button>
                  </div>
                </form>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
