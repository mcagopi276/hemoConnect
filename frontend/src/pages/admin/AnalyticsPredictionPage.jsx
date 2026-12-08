import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { aiAnalyticsApi } from '../../api/endpoints';
import { BloodStockBarChart, ComponentStockBarChart } from '../../components/charts/AnalyticsCharts';
import { EmptyState, ErrorBanner, LoadingSpinner } from '../../components/common/UiComponents';
import { BLOOD_GROUPS, COMPONENT_TYPES, extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function AnalyticsPredictionPage() {
  const [overview, setOverview] = useState(null);
  const [forecasts, setForecasts] = useState([]);
  const [form, setForm] = useState({ bloodGroup: 'O_NEG', componentType: 'PRBC', horizonDays: 7 });
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    try {
      const [oRes, fRes] = await Promise.all([
        aiAnalyticsApi.getOverview(),
        aiAnalyticsApi.listForecasts(),
      ]);
      setOverview(oRes.data);
      setForecasts(fRes.data || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load analytics'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const runForecast = async (e) => {
    e.preventDefault();
    setGenerating(true);
    try {
      await aiAnalyticsApi.generateForecast({
        ...form,
        horizonDays: Number(form.horizonDays),
      });
      toast.success('Demand forecast generated!');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    } finally {
      setGenerating(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Analytics & Stock Demand Prediction</h2>
      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="font-bold text-slate-900 mb-3">Network Stock by Blood Group</h3>
          <BloodStockBarChart data={overview?.stockByBloodGroup || []} />
        </div>
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="font-bold text-slate-900 mb-3">Network Stock by Component</h3>
          <ComponentStockBarChart data={overview?.stockByComponent || []} />
        </div>
      </div>

      {/* Forecast Generator */}
      <form onSubmit={runForecast} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-wrap gap-4 items-end">
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Blood Group</label>
          <select value={form.bloodGroup} onChange={(e) => setForm({ ...form, bloodGroup: e.target.value })} className="px-3 py-2 border rounded-lg text-sm bg-white">
            {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Component</label>
          <select value={form.componentType} onChange={(e) => setForm({ ...form, componentType: e.target.value })} className="px-3 py-2 border rounded-lg text-sm bg-white">
            {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Forecast Horizon</label>
          <select value={form.horizonDays} onChange={(e) => setForm({ ...form, horizonDays: e.target.value })} className="px-3 py-2 border rounded-lg text-sm bg-white">
            <option value="7">7 Days</option>
            <option value="14">14 Days</option>
            <option value="30">30 Days</option>
          </select>
        </div>
        <button type="submit" disabled={generating} className="px-5 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold disabled:opacity-60">
          {generating ? 'Forecasting...' : 'Run Baseline Forecast'}
        </button>
      </form>

      {/* Forecast History Table */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
        <table className="w-full text-sm text-left">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b">
            <tr>
              <th className="px-4 py-3">Target</th>
              <th className="px-4 py-3">Horizon</th>
              <th className="px-4 py-3">Predicted Demand (Range)</th>
              <th className="px-4 py-3">Confidence</th>
              <th className="px-4 py-3">Model & Limitations</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100 text-xs">
            {forecasts.length === 0 ? (
              <tr>
                <td colSpan={5} className="px-4 py-8">
                  <EmptyState title="No demand forecasts generated yet" subtitle="Run a baseline forecast above to view 7, 14, or 30-day stock projections." />
                </td>
              </tr>
            ) : (
              forecasts.map((f) => (
                <tr key={f.id}>
                  <td className="px-4 py-3 font-bold text-red-600">
                    {formatBloodGroup(f.bloodGroup)} • {f.componentType}
                    <div className="text-slate-500 font-normal">{f.hospitalName}</div>
                  </td>
                  <td className="px-4 py-3">{f.forecastHorizonDays}d (until {f.forecastDate})</td>
                  <td className="px-4 py-3 font-semibold text-slate-900">
                    {f.predictedDemandUnits} units ({f.predictedLowerBound} – {f.predictedUpperBound})
                  </td>
                  <td className="px-4 py-3 font-semibold">{(Number(f.confidenceScore) * 100).toFixed(1)}%</td>
                  <td className="px-4 py-3 max-w-md space-y-1">
                    <div className="font-mono text-[11px] text-slate-700">{f.modelVersion}</div>
                    <div className="text-slate-600">{f.methodologyNote}</div>
                    <div className="text-amber-800">{f.limitationsNote}</div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
