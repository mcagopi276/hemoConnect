import React, { useEffect, useState } from 'react';
import { donorApi } from '../../api/endpoints';
import { DonorLeafletMap } from '../../components/maps/DonorLeafletMap';
import { EmptyState, ErrorBanner, LoadingSpinner } from '../../components/common/UiComponents';
import { BLOOD_GROUPS, COMPONENT_TYPES, extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function DonorMapPage() {
  const [bloodGroup, setBloodGroup] = useState('');
  const [componentType, setComponentType] = useState('PRBC');
  const [cityInput, setCityInput] = useState('');
  const [appliedCity, setAppliedCity] = useState('');
  const [radiusKm, setRadiusKm] = useState(10);
  const [centerLat] = useState(18.516726);
  const [centerLng] = useState(73.841520);
  const [donors, setDonors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchMarkers = async () => {
    setLoading(true);
    setError('');
    try {
      const params = appliedCity
        ? { city: appliedCity }
        : { lat: centerLat, lng: centerLng, radiusKm };
      if (bloodGroup) {
        params.bloodGroup = bloodGroup;
        params.componentType = componentType;
      }
      const res = await donorApi.mapMarkers(params);
      setDonors(res.data || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load donor map'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMarkers();
  }, [bloodGroup, componentType, radiusKm, appliedCity]);

  const applyCity = (e) => {
    e.preventDefault();
    setAppliedCity(cityInput.trim());
  };

  const clearCity = () => {
    setCityInput('');
    setAppliedCity('');
  };

  const mapLat = appliedCity && donors.length > 0 ? Number(donors[0].approxLatitude) : centerLat;
  const mapLng = appliedCity && donors.length > 0 ? Number(donors[0].approxLongitude) : centerLng;

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900">Privacy-Safe Donor Map (Leaflet)</h2>
          <p className="text-xs text-slate-500">Displays approximate (~1.1 km masked) donor locations with city, blood group, and radius filters</p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <form onSubmit={applyCity} className="flex items-center gap-1.5">
            <input
              type="text"
              aria-label="Filter by city"
              value={cityInput}
              onChange={(e) => setCityInput(e.target.value)}
              placeholder="City (e.g. Pune)"
              className="px-3 py-1.5 border rounded-lg text-sm bg-white w-36"
            />
            <button
              type="submit"
              className="px-3 py-1.5 rounded-lg bg-slate-900 text-white text-xs font-semibold hover:bg-slate-800"
            >
              Filter
            </button>
            {appliedCity && (
              <button
                type="button"
                onClick={clearCity}
                className="px-2.5 py-1.5 rounded-lg border border-slate-300 text-xs font-medium text-slate-600 hover:bg-slate-50"
              >
                Clear
              </button>
            )}
          </form>
          <select aria-label="Blood Group Filter" value={bloodGroup} onChange={(e) => setBloodGroup(e.target.value)} className="px-3 py-1.5 border rounded-lg text-sm bg-white">
            <option value="">All Blood Groups</option>
            {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>)}
          </select>
          <select aria-label="Component Filter" value={componentType} onChange={(e) => setComponentType(e.target.value)} className="px-3 py-1.5 border rounded-lg text-sm bg-white">
            {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
          <div className="flex rounded-lg border border-slate-300 overflow-hidden bg-white">
            {[5, 10, 25, 50].map((r) => (
              <button
                key={r}
                type="button"
                disabled={Boolean(appliedCity)}
                onClick={() => setRadiusKm(r)}
                className={`px-3 py-1.5 text-xs font-semibold disabled:opacity-40 ${
                  radiusKm === r && !appliedCity ? 'bg-red-600 text-white' : 'text-slate-700 hover:bg-slate-50'
                }`}
              >
                {r} km
              </button>
            ))}
          </div>
        </div>
      </div>

      {error && <ErrorBanner message={error} />}
      {loading ? (
        <LoadingSpinner label="Loading approximate donor markers..." />
      ) : (
        <>
          <DonorLeafletMap key={`${mapLat}-${mapLng}-${appliedCity}`} centerLat={mapLat} centerLng={mapLng} radiusKm={radiusKm} donors={donors} />
          {donors.length === 0 && (
            <EmptyState
              title="No matching donors on map"
              subtitle={appliedCity ? `No available donors found in "${appliedCity}".` : `No available donors found within ${radiusKm} km.`}
            />
          )}
        </>
      )}
      <p className="text-xs text-slate-500">
        Showing {donors.length} available donor marker(s){appliedCity ? ` in "${appliedCity}"` : ` within ${radiusKm} km`}.
      </p>
    </div>
  );
}
