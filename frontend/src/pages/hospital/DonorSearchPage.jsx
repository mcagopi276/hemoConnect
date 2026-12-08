import React, { useState } from 'react';
import { Search } from 'lucide-react';
import { donorApi } from '../../api/endpoints';
import { EmptyState, ErrorBanner, LoadingSpinner, SafetyDisclaimerBanner, StatusBadge } from '../../components/common/UiComponents';
import { BLOOD_GROUPS, COMPONENT_TYPES, extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function DonorSearchPage() {
  const [filters, setFilters] = useState({
    bloodGroup: '',
    componentType: 'PRBC',
    city: 'Pune',
    radiusKm: '25',
    lat: '18.516726',
    lng: '73.841520',
    availableOnly: true,
  });
  const [results, setResults] = useState([]);
  const [searched, setSearched] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSearch = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const params = {
        availableOnly: filters.availableOnly,
        page: 0,
        size: 30,
      };
      if (filters.bloodGroup) params.bloodGroup = filters.bloodGroup;
      if (filters.bloodGroup && filters.componentType) params.componentType = filters.componentType;
      if (filters.city) params.city = filters.city;
      if (filters.radiusKm && filters.lat && filters.lng) {
        params.radiusKm = Number(filters.radiusKm);
        params.lat = Number(filters.lat);
        params.lng = Number(filters.lng);
      }
      const res = await donorApi.search(params);
      setResults(res.data.content || []);
      setSearched(true);
    } catch (err) {
      setError(extractApiError(err, 'Search failed'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Component-Compatible Donor Search</h2>
      <SafetyDisclaimerBanner />
      {error && <ErrorBanner message={error} />}

      <form onSubmit={handleSearch} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-4 items-end">
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Recipient Blood Group</label>
          <select value={filters.bloodGroup} onChange={(e) => setFilters({ ...filters, bloodGroup: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
            <option value="">All Groups</option>
            {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Blood Component</label>
          <select value={filters.componentType} onChange={(e) => setFilters({ ...filters, componentType: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
            {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">City</label>
          <input value={filters.city} onChange={(e) => setFilters({ ...filters, city: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Radius (km)</label>
          <select value={filters.radiusKm} onChange={(e) => setFilters({ ...filters, radiusKm: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
            <option value="5">5 km</option>
            <option value="10">10 km</option>
            <option value="25">25 km</option>
            <option value="50">50 km</option>
          </select>
        </div>
        <div className="flex items-center gap-2 pb-2 text-xs font-medium">
          <input type="checkbox" checked={filters.availableOnly} onChange={(e) => setFilters({ ...filters, availableOnly: e.target.checked })} />
          <span>Available Only</span>
        </div>
        <button type="submit" className="px-4 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold inline-flex items-center justify-center gap-2">
          <Search className="w-4 h-4" /> Search
        </button>
      </form>

      {loading ? (
        <LoadingSpinner />
      ) : searched && results.length === 0 ? (
        <EmptyState title="No compatible donors matched your filters" />
      ) : results.length > 0 ? (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Donor Code</th>
                <th className="px-4 py-3">Blood Group</th>
                <th className="px-4 py-3">City</th>
                <th className="px-4 py-3">Approx Distance</th>
                <th className="px-4 py-3">Donations</th>
                <th className="px-4 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {results.map((d) => (
                <tr key={d.donorId}>
                  <td className="px-4 py-3 font-mono text-xs">{d.donorCode}</td>
                  <td className="px-4 py-3 font-bold text-red-600">{formatBloodGroup(d.bloodGroup)}</td>
                  <td className="px-4 py-3">{d.city}, {d.state}</td>
                  <td className="px-4 py-3">{d.approxDistanceKm != null ? `${d.approxDistanceKm} km` : '—'}</td>
                  <td className="px-4 py-3">{d.totalDonations}</td>
                  <td className="px-4 py-3"><StatusBadge status={d.screeningStatus} /></td>
                </tr>
              ))}
            </tbody>
          </table>
          <p className="p-3 text-[11px] text-slate-500 bg-slate-50 border-t">
            Privacy Protection: Donor phone numbers, emails, and exact GPS coordinates are hidden until a donor accepts an emergency request.
          </p>
        </div>
      ) : null}
    </div>
  );
}
