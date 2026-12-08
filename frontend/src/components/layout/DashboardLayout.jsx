import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  Activity,
  Award,
  BarChart3,
  Bell,
  Bot,
  Building2,
  CalendarCheck,
  Droplets,
  HeartPulse,
  History,
  LayoutDashboard,
  LogOut,
  MapPin,
  Menu,
  Megaphone,
  Search,
  ShieldCheck,
  Siren,
  UserCheck,
  X,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import { useWebSocket } from '../../context/WebSocketContext';
import { formatDateTime } from '../../utils/formatters';

export function DashboardLayout({ children }) {
  const { user, logout } = useAuth();
  const { lang, changeLanguage, t } = useLanguage();
  const { connected, unreadCount, notifications, markRead, markAllRead } = useWebSocket();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [notifOpen, setNotifOpen] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();

  const navItems = React.useMemo(() => {
    if (!user) return [];
    if (user.role === 'DONOR') {
      return [
        { to: '/donor/dashboard', label: t('dashboard'), icon: LayoutDashboard },
        { to: '/donor/profile', label: t('profile'), icon: UserCheck },
        { to: '/donor/map', label: t('donorMap'), icon: MapPin },
        { to: '/donor/requests', label: t('requestTracking'), icon: Siren },
        { to: '/donor/appointments', label: t('appointments'), icon: CalendarCheck },
        { to: '/donor/donations', label: t('donations'), icon: History },
        { to: '/donor/campaigns', label: t('campaigns'), icon: Megaphone },
        { to: '/donor/rewards', label: t('rewardsCerts'), icon: Award },
        { to: '/chatbot', label: t('aiChatbot'), icon: Bot },
      ];
    }
    if (user.role === 'HOSPITAL') {
      return [
        { to: '/hospital/dashboard', label: t('dashboard'), icon: LayoutDashboard },
        { to: '/hospital/profile', label: 'Facility Profile', icon: Building2 },
        { to: '/hospital/emergency-request', label: t('emergencyRequest'), icon: Siren },
        { to: '/hospital/requests', label: t('requestTracking'), icon: Activity },
        { to: '/hospital/donor-search', label: t('donorSearch'), icon: Search },
        { to: '/hospital/donor-map', label: t('donorMap'), icon: MapPin },
        { to: '/hospital/inventory', label: t('inventory'), icon: Droplets },
        { to: '/hospital/appointments', label: t('appointments'), icon: CalendarCheck },
        { to: '/hospital/donations', label: t('donations'), icon: History },
        { to: '/hospital/campaigns', label: t('campaigns'), icon: Megaphone },
        { to: '/hospital/analytics', label: t('analytics'), icon: BarChart3 },
        { to: '/chatbot', label: t('aiChatbot'), icon: Bot },
      ];
    }
    return [
      { to: '/admin/dashboard', label: t('dashboard'), icon: LayoutDashboard },
      { to: '/admin/management', label: t('adminUsers'), icon: ShieldCheck },
      { to: '/admin/requests', label: t('requestTracking'), icon: Siren },
      { to: '/admin/donor-map', label: t('donorMap'), icon: MapPin },
      { to: '/admin/inventory', label: t('inventory'), icon: Droplets },
      { to: '/admin/campaigns', label: t('campaigns'), icon: Megaphone },
      { to: '/admin/analytics', label: t('analytics'), icon: BarChart3 },
      { to: '/chatbot', label: t('aiChatbot'), icon: Bot },
    ];
  }, [user, lang]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="min-h-screen flex bg-slate-50">
      {/* Mobile overlay */}
      {sidebarOpen && (
        <div
          className="fixed inset-0 bg-slate-900/50 z-30 lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      {/* Dark Navy Sidebar */}
      <aside
        className={`fixed inset-y-0 left-0 z-40 w-64 bg-slate-900 text-slate-100 flex flex-col transition-transform lg:translate-x-0 lg:static ${
          sidebarOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="h-16 px-5 flex items-center justify-between border-b border-slate-800">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-lg bg-red-600 flex items-center justify-center shadow">
              <HeartPulse className="w-5 h-5 text-white" />
            </div>
            <div>
              <span className="font-bold text-white tracking-tight block leading-none">HemoConnect</span>
              <span className="text-[10px] text-slate-400 uppercase tracking-widest">{user?.role}</span>
            </div>
          </Link>
          <button className="lg:hidden text-slate-400" onClick={() => setSidebarOpen(false)}>
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-1">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = location.pathname === item.to;
            return (
              <Link
                key={item.to}
                to={item.to}
                onClick={() => setSidebarOpen(false)}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition ${
                  active
                    ? 'bg-red-600 text-white shadow-sm'
                    : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span className="truncate">{item.label}</span>
              </Link>
            );
          })}
        </nav>

        <div className="p-4 border-t border-slate-800">
          <div className="text-xs text-slate-400 mb-2 truncate">{user?.email}</div>
          <button
            onClick={handleLogout}
            className="w-full flex items-center justify-center gap-2 px-3 py-2 rounded-lg bg-slate-800 hover:bg-red-600/90 text-slate-200 hover:text-white text-sm font-medium transition"
          >
            <LogOut className="w-4 h-4" />
            {t('logout')}
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col min-w-0">
        <header className="h-16 bg-white border-b border-slate-200 px-4 lg:px-6 flex items-center justify-between sticky top-0 z-20">
          <div className="flex items-center gap-3">
            <button
              onClick={() => setSidebarOpen(true)}
              className="lg:hidden p-2 rounded-lg text-slate-600 hover:bg-slate-100"
            >
              <Menu className="w-5 h-5" />
            </button>
            <div>
              <h1 className="text-sm font-semibold text-slate-800">Welcome, {user?.fullName}</h1>
              <div className="flex items-center gap-2 text-xs text-slate-500">
                <span className={`w-2 h-2 rounded-full ${connected ? 'bg-emerald-500' : 'bg-slate-300'}`} />
                <span>{connected ? 'Live Alerts Connected' : 'Connecting Live Alerts...'}</span>
              </div>
            </div>
          </div>

          <div className="flex items-center gap-3">
            {/* Language Switcher */}
            <select
              aria-label="Language"
              value={lang}
              onChange={(e) => changeLanguage(e.target.value)}
              className="text-xs font-medium border border-slate-300 rounded-lg px-2.5 py-1.5 bg-white text-slate-700 focus:outline-none focus:ring-2 focus:ring-red-500"
            >
              <option value="en">English</option>
              <option value="hi">हिन्दी</option>
              <option value="mr">मराठी</option>
            </select>

            {/* Notification Bell */}
            <div className="relative">
              <button
                onClick={() => setNotifOpen((o) => !o)}
                className="relative p-2 rounded-lg border border-slate-200 hover:bg-slate-100 text-slate-700"
                aria-label="Notifications"
              >
                <Bell className="w-4 h-4" />
                {unreadCount > 0 && (
                  <span className="absolute -top-1 -right-1 bg-red-600 text-white text-[10px] font-bold px-1.5 py-0.5 rounded-full">
                    {unreadCount}
                  </span>
                )}
              </button>

              {notifOpen && (
                <div className="absolute right-0 mt-2 w-80 sm:w-96 bg-white rounded-xl shadow-xl border border-slate-200 z-50 overflow-hidden">
                  <div className="px-4 py-3 border-b border-slate-100 flex items-center justify-between">
                    <span className="text-sm font-semibold text-slate-800">{t('notifications')}</span>
                    <button
                      onClick={markAllRead}
                      className="text-xs font-medium text-red-600 hover:underline"
                    >
                      Mark all read
                    </button>
                  </div>
                  <div className="max-h-80 overflow-y-auto divide-y divide-slate-100">
                    {notifications.length === 0 ? (
                      <p className="p-4 text-xs text-slate-500 text-center">No notifications yet.</p>
                    ) : (
                      notifications.map((n) => (
                        <div
                          key={n.id}
                          onClick={() => !n.read && markRead(n.id)}
                          className={`p-3.5 cursor-pointer hover:bg-slate-50 ${
                            n.read ? 'bg-white' : 'bg-red-50/40'
                          }`}
                        >
                          <div className="flex items-start justify-between gap-2">
                            <p className="text-xs font-semibold text-slate-900">{n.title}</p>
                            {!n.read && <span className="w-2 h-2 rounded-full bg-red-600 shrink-0 mt-1" />}
                          </div>
                          <p className="text-xs text-slate-600 mt-1">{n.message}</p>
                          <p className="text-[10px] text-slate-400 mt-1">{formatDateTime(n.createdAt)}</p>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        </header>

        <main className="flex-1 p-4 lg:p-6 max-w-7xl w-full mx-auto space-y-6">{children}</main>
      </div>
    </div>
  );
}
