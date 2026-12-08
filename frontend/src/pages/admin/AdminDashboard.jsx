import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Activity, Building2, Droplets, Siren, Users } from 'lucide-react';
import { aiAnalyticsApi } from '../../api/endpoints';
import { BloodStockBarChart, ComponentStockBarChart } from '../../components/charts/AnalyticsCharts';
import { ErrorBanner, KpiCard, LoadingSpinner } from '../../components/common/UiComponents';
import { extractApiError } from '../../utils/formatters';

export default function AdminDashboard() {
  const [overview, setOverview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    aiAnalyticsApi
      .getOverview()
      .then((res) => setOverview(res.data))
      .catch((err) => setError(extractApiError(err, 'Failed to load admin overview')))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900">Administrator Network Overview</h2>
          <p className="text-xs text-slate-500">Live platform telemetry across donors, hospitals, requests, and blood inventory</p>
        </div>
        {overview?.pendingHospitals > 0 && (
          <Link
            to="/admin/management"
            className="px-4 py-2 rounded-lg bg-amber-600 hover:bg-amber-700 text-white text-xs font-semibold"
          >
            {overview.pendingHospitals} Pending Hospital Verification(s) →
          </Link>
        )}
      </div>

      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
        <KpiCard title="Available Donors" value={overview?.availableDonors ?? 0} subtitle={`Total Donors: ${overview?.totalDonors ?? 0}`} icon={Users} accent="emerald" />
        <KpiCard title="Verified Hospitals" value={overview?.verifiedHospitals ?? 0} subtitle={`Pending: ${overview?.pendingHospitals ?? 0}`} icon={Building2} accent="navy" />
        <KpiCard title="Active Requests" value={overview?.activeRequests ?? 0} subtitle={`Critical: ${overview?.criticalRequests ?? 0}`} icon={Siren} accent="crimson" />
        <KpiCard title="Available Units" value={overview?.totalAvailableUnits ?? 0} subtitle={`Expiring Soon: ${overview?.expiringSoonBatches ?? 0}`} icon={Droplets} accent="amber" />
        <KpiCard title="Cleared Donations" value={overview?.totalClearedDonations ?? 0} subtitle={`Total Users: ${overview?.totalUsers ?? 0}`} icon={Activity} accent="emerald" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="font-bold text-slate-900 mb-3">Available Stock by Blood Group</h3>
          <BloodStockBarChart data={overview?.stockByBloodGroup || []} />
        </div>
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="font-bold text-slate-900 mb-3">Available Stock by Blood Component</h3>
          <ComponentStockBarChart data={overview?.stockByComponent || []} />
        </div>
      </div>
    </div>
  );
}
