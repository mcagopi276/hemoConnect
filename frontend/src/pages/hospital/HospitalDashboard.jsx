import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { AlertTriangle, Droplets, ShieldAlert, Siren, Users } from 'lucide-react';
import { hospitalApi, inventoryApi, requestApi } from '../../api/endpoints';
import { EmptyState, ErrorBanner, KpiCard, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { extractApiError, formatBloodGroup, getCountdownText } from '../../utils/formatters';

export default function HospitalDashboard() {
  const [hospital, setHospital] = useState(null);
  const [requests, setRequests] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [expiring, setExpiring] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      hospitalApi.getMyProfile(),
      requestApi.list({ page: 0, size: 10 }),
      inventoryApi.list({ page: 0, size: 20 }),
      inventoryApi.expiringSoon(3),
    ])
      .then(([hRes, rRes, iRes, eRes]) => {
        setHospital(hRes.data);
        setRequests(rRes.data.content || []);
        setInventory(iRes.data.content || []);
        setExpiring(eRes.data || []);
      })
      .catch((err) => setError(extractApiError(err, 'Failed to load hospital dashboard')))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  const availableUnits = inventory
    .filter((i) => i.status === 'AVAILABLE')
    .reduce((acc, i) => acc + i.unitsAvailable, 0);
  const quarantineCount = inventory.filter((i) => i.status === 'QUARANTINE').length;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900">{hospital?.hospitalName}</h2>
          <p className="text-xs text-slate-500">
            {hospital?.hospitalCode} • License: {hospital?.registrationNumber} •{' '}
            <StatusBadge status={hospital?.verificationStatus} />
          </p>
        </div>
        {hospital?.verificationStatus === 'VERIFIED' && (
          <Link
            to="/hospital/emergency-request"
            className="px-4 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold inline-flex items-center gap-2"
          >
            <Siren className="w-4 h-4" /> Raise Emergency Request
          </Link>
        )}
      </div>

      {hospital?.verificationStatus !== 'VERIFIED' && (
        <div className="bg-amber-50 border border-amber-200 rounded-xl p-4 text-sm text-amber-900 flex items-start gap-2.5">
          <ShieldAlert className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
          <div>
            <strong>Verification Status: {hospital?.verificationStatus}.</strong> Your facility must be verified by an Administrator before raising emergency blood requests or managing stock.
          </div>
        </div>
      )}

      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <KpiCard title="Available Blood Units" value={availableUnits} subtitle={`Threshold: ${hospital?.lowStockThresholdUnits} units`} icon={Droplets} accent="crimson" />
        <KpiCard title="Batches in Quarantine" value={quarantineCount} subtitle="Awaiting TTI/NAT clearance" icon={AlertTriangle} accent="amber" />
        <KpiCard title="Expiring Within 3 Days" value={expiring.length} subtitle="Prioritize FEFO issue" icon={AlertTriangle} accent="navy" />
        <KpiCard title="Active Requests" value={requests.filter((r) => !['FULFILLED', 'CANCELLED', 'EXPIRED'].includes(r.status)).length} subtitle="Real-time donor matching" icon={Users} accent="emerald" />
      </div>

      {/* Recent Requests */}
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="font-bold text-slate-900">Recent Blood Requests</h3>
          <Link to="/hospital/requests" className="text-xs font-semibold text-red-600 hover:underline">
            Track All →
          </Link>
        </div>
        {requests.length === 0 ? (
          <EmptyState title="No blood requests raised yet" />
        ) : (
          <div className="divide-y divide-slate-100 text-sm">
            {requests.slice(0, 5).map((r) => (
              <div key={r.id} className="py-3 flex flex-wrap items-center justify-between gap-3">
                <div>
                  <span className="font-mono text-xs text-slate-500 mr-2">{r.requestCode}</span>
                  <span className="font-bold text-red-600">{formatBloodGroup(r.bloodGroup)} {r.componentType}</span>
                  <span className="text-xs text-slate-600 ml-2">
                    ({r.unitsFulfilled}/{r.unitsRequired} units) • Radius {r.searchRadiusKm} km • {getCountdownText(r.responseDeadline)}
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <StatusBadge status={r.urgencyLevel} />
                  <StatusBadge status={r.status} />
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
