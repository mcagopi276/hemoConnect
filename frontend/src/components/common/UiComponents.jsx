import React from 'react';
import { AlertTriangle, Inbox, Loader2, ShieldAlert } from 'lucide-react';
import { useLanguage } from '../../context/LanguageContext';

export function KpiCard({ title, value, subtitle, icon: Icon, accent = 'crimson' }) {
  const colorMap = {
    crimson: 'bg-red-50 text-red-600 border-red-100',
    navy: 'bg-slate-100 text-slate-800 border-slate-200',
    emerald: 'bg-emerald-50 text-emerald-700 border-emerald-100',
    amber: 'bg-amber-50 text-amber-700 border-amber-100',
  };

  return (
    <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex items-start justify-between">
      <div>
        <p className="text-xs font-semibold uppercase tracking-wider text-slate-500">{title}</p>
        <p className="mt-2 text-2xl font-bold text-slate-900">{value}</p>
        {subtitle && <p className="mt-1 text-xs text-slate-500">{subtitle}</p>}
      </div>
      {Icon && (
        <div className={`p-3 rounded-lg border ${colorMap[accent] || colorMap.crimson}`}>
          <Icon className="w-5 h-5" />
        </div>
      )}
    </div>
  );
}

export function StatusBadge({ status }) {
  const s = String(status || '').toUpperCase();
  let cls = 'bg-slate-100 text-slate-700 border-slate-200';
  if (['ACTIVE', 'VERIFIED', 'AVAILABLE', 'CLEARED', 'FULFILLED', 'ACCEPTED', 'PASSED', 'PROTOTYPE_ELIGIBLE', 'COMPLETED'].includes(s)) {
    cls = 'bg-emerald-50 text-emerald-700 border-emerald-200';
  } else if (['CRITICAL', 'REJECTED', 'SUSPENDED', 'EXPIRED', 'DISCARDED', 'REACTIVE_HOLD', 'PERMANENTLY_DEFERRED', 'SECURITY_ALERT'].includes(s)) {
    cls = 'bg-red-50 text-red-700 border-red-200';
  } else if (['PENDING', 'PENDING_VERIFICATION', 'QUARANTINE', 'URGENT', 'MATCHING', 'IN_PROGRESS', 'TEMPORARILY_DEFERRED', 'WARN', 'NOTIFIED'].includes(s)) {
    cls = 'bg-amber-50 text-amber-700 border-amber-200';
  }
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border ${cls}`}>
      {status}
    </span>
  );
}

export function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="flex flex-col items-center justify-center py-12 text-slate-500">
      <Loader2 className="w-7 h-7 animate-spin text-red-600 mb-2" />
      <p className="text-sm font-medium">{label}</p>
    </div>
  );
}

export function EmptyState({ title = 'No records found', description = 'Try adjusting your filters or creating a new entry.' }) {
  return (
    <div className="bg-white rounded-xl border border-dashed border-slate-300 p-10 text-center">
      <Inbox className="w-10 h-10 text-slate-400 mx-auto mb-3" />
      <h3 className="text-sm font-semibold text-slate-800">{title}</h3>
      <p className="text-xs text-slate-500 mt-1">{description}</p>
    </div>
  );
}

export function ErrorBanner({ message }) {
  if (!message) return null;
  return (
    <div className="bg-red-50 border border-red-200 text-red-800 rounded-lg p-3.5 text-sm flex items-start gap-2.5">
      <AlertTriangle className="w-4 h-4 text-red-600 shrink-0 mt-0.5" />
      <span>{message}</span>
    </div>
  );
}

export function SafetyDisclaimerBanner() {
  const { t } = useLanguage();
  return (
    <div className="bg-amber-50 border border-amber-200 rounded-xl p-3.5 text-xs text-amber-900 flex items-start gap-2.5">
      <ShieldAlert className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
      <span>{t('medicalDisclaimer')}</span>
    </div>
  );
}
