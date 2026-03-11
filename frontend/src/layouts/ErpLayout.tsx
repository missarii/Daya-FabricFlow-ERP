import React, { useState } from 'react';
import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import {
  LayoutDashboard, Users, Package, Layers, Ruler, FileText, ShoppingCart,
  FileSpreadsheet, Truck, ClipboardCheck, ShieldAlert, Warehouse, MapPin,
  ScrollText, ScanBarcode, Boxes, ArrowLeftRight, BookmarkCheck, SlidersHorizontal,
  Factory, ArrowUpRight, RotateCcw, BarChart3, Shield, KeyRound, History, Settings,
  Bell, Menu, X, LogOut, Search, CheckCheck, Sparkles
} from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../hooks/useAuth';
import { NotificationItem } from '../types/erp';

interface NavItem {
  label: string;
  to: string;
  icon: React.ReactNode;
  permission?: string; // required permission to see this item
}

interface NavSection {
  group: string;
  items: NavItem[];
}

const NAV_SECTIONS: NavSection[] = [
  {
    group: 'OVERVIEW',
    items: [{ label: 'Dashboard', to: '/', icon: <LayoutDashboard className="w-4 h-4" /> }]
  },
  {
    group: 'MASTER DATA',
    items: [
      { label: 'Suppliers', to: '/suppliers', icon: <Users className="w-4 h-4" />, permission: 'SUPPLIER_READ' },
      { label: 'Materials', to: '/materials', icon: <Package className="w-4 h-4" />, permission: 'MATERIAL_READ' },
      { label: 'Categories & UOM', to: '/categories', icon: <Layers className="w-4 h-4" />, permission: 'MATERIAL_READ' }
    ]
  },
  {
    group: 'PROCUREMENT',
    items: [
      { label: 'Requisitions', to: '/requisitions', icon: <FileText className="w-4 h-4" />, permission: 'PR_CREATE' },
      { label: 'Purchase Orders', to: '/purchase-orders', icon: <ShoppingCart className="w-4 h-4" />, permission: 'PO_CREATE' },
      { label: 'Supplier Quotations', to: '/quotations', icon: <FileSpreadsheet className="w-4 h-4" />, permission: 'SUPPLIER_READ' }
    ]
  },
  {
    group: 'RECEIVING & QUALITY',
    items: [
      { label: 'Goods Receipts (GRN)', to: '/goods-receipts', icon: <Truck className="w-4 h-4" />, permission: 'GRN_RECEIVE' },
      { label: 'Quality Inspections', to: '/inspections', icon: <ClipboardCheck className="w-4 h-4" />, permission: 'QUALITY_INSPECT' },
      { label: 'NCR Management', to: '/ncr', icon: <ShieldAlert className="w-4 h-4" />, permission: 'QUALITY_INSPECT' }
    ]
  },
  {
    group: 'WAREHOUSE',
    items: [
      { label: 'Warehouses & Bins', to: '/warehouses', icon: <Warehouse className="w-4 h-4" />, permission: 'WAREHOUSE_MANAGE' },
      { label: 'Fabric Rolls', to: '/fabric-rolls', icon: <ScrollText className="w-4 h-4" />, permission: 'INVENTORY_READ' },
      { label: 'Barcode Scanner', to: '/scanner', icon: <ScanBarcode className="w-4 h-4" />, permission: 'INVENTORY_READ' }
    ]
  },
  {
    group: 'INVENTORY',
    items: [
      { label: 'Stock Overview', to: '/inventory', icon: <Boxes className="w-4 h-4" />, permission: 'INVENTORY_READ' },
      { label: 'Stock Movements', to: '/movements', icon: <History className="w-4 h-4" />, permission: 'INVENTORY_READ' },
      { label: 'Reservations', to: '/reservations', icon: <BookmarkCheck className="w-4 h-4" />, permission: 'PRODUCTION_RESERVE' },
      { label: 'Stock Transfers', to: '/transfers', icon: <ArrowLeftRight className="w-4 h-4" />, permission: 'INVENTORY_TRANSFER' },
      { label: 'Adjustments & Counts', to: '/adjustments', icon: <SlidersHorizontal className="w-4 h-4" />, permission: 'INVENTORY_ADJUST' }
    ]
  },
  {
    group: 'PRODUCTION',
    items: [
      { label: 'Production Orders', to: '/production-orders', icon: <Factory className="w-4 h-4" />, permission: 'PRODUCTION_RESERVE' },
      { label: 'Material Issues', to: '/material-issues', icon: <ArrowUpRight className="w-4 h-4" />, permission: 'PRODUCTION_ISSUE' },
      { label: 'Returns & Wastage', to: '/consumption', icon: <RotateCcw className="w-4 h-4" />, permission: 'PRODUCTION_ISSUE' }
    ]
  },
  {
    group: 'REPORTS',
    items: [{ label: 'Analytics & Exports', to: '/reports', icon: <BarChart3 className="w-4 h-4" />, permission: 'REPORT_VIEW' }]
  },
  {
    group: 'ADMINISTRATION',
    items: [
      { label: 'Users & Roles', to: '/admin/users', icon: <Shield className="w-4 h-4" />, permission: 'ADMIN_MANAGE' },
      { label: 'Audit Logs', to: '/admin/audit', icon: <KeyRound className="w-4 h-4" />, permission: 'AUDIT_VIEW' },
      { label: 'System Settings', to: '/admin/settings', icon: <Settings className="w-4 h-4" />, permission: 'ADMIN_MANAGE' }
    ]
  }
];

export const ErpLayout: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [notifOpen, setNotifOpen] = useState(false);
  const [scanInput, setScanInput] = useState('');

  const filteredSections = React.useMemo(() => {
    if (!user) return [];
    const isAdmin = user.roles.includes('SYSTEM_ADMIN') || user.roles.includes('ERP_MANAGER');
    return NAV_SECTIONS.map((sec) => {
      const items = sec.items.filter(
        (item) => !item.permission || isAdmin || user.permissions.includes(item.permission)
      );
      return { ...sec, items };
    }).filter((sec) => sec.items.length > 0);
  }, [user]);

  const { data: notifications = [] } = useQuery<NotificationItem[]>({
    queryKey: ['notifications'],
    queryFn: async () => (await api.get('/notifications')).data.data,
    refetchInterval: 20000
  });

  const unreadCount = notifications.filter((n) => !n.read).length;

  const handleQuickScan = (e: React.FormEvent) => {
    e.preventDefault();
    if (scanInput.trim()) {
      navigate(`/scanner?code=${encodeURIComponent(scanInput.trim())}`);
      setScanInput('');
    }
  };

  const handleMarkAllRead = async () => {
    await api.post('/notifications/read-all');
    queryClient.invalidateQueries({ queryKey: ['notifications'] });
  };

  return (
    <div className="min-h-screen flex bg-gradient-to-br from-slate-50 via-blue-50/30 to-indigo-50/40 text-slate-900">
      {/* Sidebar */}
      <aside
        className={`fixed inset-y-0 left-0 z-40 flex flex-col bg-slate-950/95 backdrop-blur-xl text-slate-200 transition-all duration-200 border-r border-slate-800/80 shadow-xl ${
          collapsed ? 'w-[72px]' : 'w-64'
        } ${mobileOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}`}
      >
        <div className="h-16 flex items-center justify-between px-4 border-b border-slate-800/80">
          <div className="flex items-center gap-2.5 overflow-hidden">
            <div className="w-9 h-9 shrink-0 relative">
              <img src="/images/logo.png" alt="Daya Logo" className="w-8 h-8 rounded-xl drop-shadow-lg object-contain" />
              <div className="absolute -inset-0.5 bg-gradient-to-r from-blue-500 to-indigo-600 rounded-xl blur opacity-30 animate-[pulse_2s_cubic-bezier(0.4,0,0.6,1)_infinite]"></div>
            </div>
            {!collapsed && (
              <div className="truncate">
                <div className="text-sm font-extrabold tracking-wide text-white">DAYA FABRICFLOW</div>
                <div className="text-[10px] font-medium text-blue-400 tracking-widest">ENTERPRISE ERP</div>
              </div>
            )}
          </div>
          <button
            onClick={() => setMobileOpen(false)}
            className="lg:hidden p-1 rounded-lg hover:bg-slate-800 text-slate-400"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto scrollbar-thin py-4 px-2.5 space-y-5">
          {filteredSections.map((sec) => (
            <div key={sec.group}>
              {!collapsed && (
                <div className="px-3 mb-1.5 text-[10px] font-bold uppercase tracking-widest text-slate-500">
                  {sec.group}
                </div>
              )}
              <div className="space-y-0.5">
                {sec.items.map((item) => (
                  <NavLink
                    key={item.to}
                    to={item.to}
                    end={item.to === '/'}
                    onClick={() => setMobileOpen(false)}
                    title={collapsed ? item.label : undefined}
                    className={({ isActive }) =>
                      `flex items-center gap-3 px-3 py-2 rounded-xl text-xs font-medium transition-all ${
                        isActive
                          ? 'bg-gradient-to-r from-blue-600 to-indigo-600 text-white shadow-md shadow-blue-600/25'
                          : 'text-slate-400 hover:text-white hover:bg-slate-900'
                      }`
                    }
                  >
                    <span className="shrink-0">{item.icon}</span>
                    {!collapsed && <span className="truncate">{item.label}</span>}
                  </NavLink>
                ))}
              </div>
            </div>
          ))}
        </nav>

        <div className="p-3 border-t border-slate-800/80">
          <button
            onClick={async () => {
              await logout();
              navigate('/login');
            }}
            className="w-full flex items-center justify-center gap-2 px-3 py-2 rounded-xl text-xs font-semibold text-rose-300 hover:bg-rose-500/10 hover:text-rose-200 transition-colors"
          >
            <LogOut className="w-4 h-4" />
            {!collapsed && <span>Sign Out</span>}
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className={`flex-1 flex flex-col min-w-0 transition-all duration-200 ${collapsed ? 'lg:pl-[72px]' : 'lg:pl-64'}`}>
        {/* Header */}
        <header className="sticky top-0 z-30 h-16 bg-white/80 backdrop-blur-xl border-b border-slate-200/80 px-4 lg:px-6 flex items-center justify-between gap-4 shadow-[0_1px_12px_-4px_rgba(15,23,42,0.06)]">
          <div className="flex items-center gap-3">
            <button
              onClick={() => setMobileOpen(true)}
              className="lg:hidden p-2 rounded-lg hover:bg-slate-100 text-slate-600"
            >
              <Menu className="w-5 h-5" />
            </button>
            <button
              onClick={() => setCollapsed(!collapsed)}
              className="hidden lg:flex p-2 rounded-lg hover:bg-slate-100 text-slate-600"
              title="Toggle sidebar"
            >
              <Menu className="w-5 h-5" />
            </button>

            <form onSubmit={handleQuickScan} className="hidden sm:flex items-center relative">
              <ScanBarcode className="w-4 h-4 text-slate-400 absolute left-3" />
              <input
                value={scanInput}
                onChange={(e) => setScanInput(e.target.value)}
                placeholder="Scan roll barcode (e.g. DFF-FAB-COT-001-0001)..."
                className="pl-9 pr-4 py-1.5 w-72 md:w-80 text-xs bg-slate-100 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:bg-white transition-all"
              />
            </form>
          </div>

          <div className="flex items-center gap-3">
            <div className="relative">
              <button
                onClick={() => setNotifOpen(!notifOpen)}
                className="relative p-2 rounded-xl hover:bg-slate-100 text-slate-600 transition-colors"
              >
                <Bell className="w-5 h-5" />
                {unreadCount > 0 && (
                  <span className="absolute -top-0.5 -right-0.5 w-4 h-4 rounded-full bg-rose-600 text-white text-[10px] font-bold flex items-center justify-center">
                    {unreadCount}
                  </span>
                )}
              </button>

              {notifOpen && (
                <div className="absolute right-0 mt-2 w-80 bg-white rounded-2xl shadow-xl border border-slate-200 overflow-hidden z-50">
                  <div className="px-4 py-3 border-b border-slate-100 flex items-center justify-between">
                    <span className="text-xs font-bold text-slate-800">Notifications ({unreadCount} unread)</span>
                    <button
                      onClick={handleMarkAllRead}
                      className="text-[11px] font-semibold text-blue-600 hover:underline flex items-center gap-1"
                    >
                      <CheckCheck className="w-3.5 h-3.5" /> Mark all read
                    </button>
                  </div>
                  <div className="max-h-80 overflow-y-auto divide-y divide-slate-100">
                    {notifications.length === 0 ? (
                      <div className="p-4 text-xs text-slate-400 text-center">No notifications</div>
                    ) : (
                      notifications.slice(0, 10).map((n) => (
                        <div key={n.id} className={`p-3 text-xs ${n.read ? 'bg-white' : 'bg-blue-50/50'}`}>
                          <div className="font-semibold text-slate-800">{n.title}</div>
                          <div className="text-slate-500 mt-0.5">{n.message}</div>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}
            </div>

            <div className="h-6 w-px bg-slate-200" />

            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-full bg-gradient-to-br from-blue-600 to-indigo-700 text-white font-bold text-xs flex items-center justify-center">
                {user?.fullName?.split(' ').map((p) => p[0]).join('').slice(0, 2) || 'DF'}
              </div>
              <div className="hidden md:block leading-tight">
                <div className="text-xs font-bold text-slate-800">{user?.fullName}</div>
                <div className="text-[10px] font-semibold text-blue-600">{user?.roles?.[0]?.replace(/_/g, ' ')}</div>
              </div>
            </div>
          </div>
        </header>

        {/* Page Body */}
        <main className="flex-1 p-4 lg:p-6 max-w-[1600px] w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
};
