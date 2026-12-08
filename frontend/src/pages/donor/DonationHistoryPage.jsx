import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { donationApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { EmptyState, ErrorBanner, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { COMPONENT_TYPES, extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function DonationHistoryPage() {
  const { user } = useAuth();
  const isHospital = user?.role === 'HOSPITAL';
  const [donations, setDonations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    donorId: '',
    componentType: 'PRBC',
    unitsDonated: 1,
    volumeMl: 350,
    donationDate: new Date().toISOString().slice(0, 10),
    hemoglobinGDl: '14.2',
    screeningClearedBy: '',
    clearImmediately: true,
    autoCreateQuarantineBatch: true,
  });

  const load = async () => {
    setLoading(true);
    try {
      const res = isHospital
        ? await donationApi.hospitalDonations({ page: 0, size: 30 })
        : await donationApi.myDonations({ page: 0, size: 30 });
      setDonations(res.data.content || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load donations'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const recordDonation = async (e) => {
    e.preventDefault();
    try {
      await donationApi.record({
        ...form,
        donorId: Number(form.donorId),
        unitsDonated: Number(form.unitsDonated),
        volumeMl: Number(form.volumeMl),
        hemoglobinGDl: form.hemoglobinGDl ? Number(form.hemoglobinGDl) : null,
      });
      toast.success('Donation recorded! Certificate & rewards issued if cleared.');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const clearDonation = async (id) => {
    try {
      await donationApi.clear(id);
      toast.success('Donation cleared & digital certificate issued!');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Donation History</h2>
      {error && <ErrorBanner message={error} />}

      {isHospital && (
        <form onSubmit={recordDonation} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm grid grid-cols-1 sm:grid-cols-3 lg:grid-cols-4 gap-4">
          <div className="sm:col-span-3 lg:col-span-4 text-sm font-bold text-slate-800">Record Completed Donation</div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Donor Profile ID</label>
            <input type="number" required value={form.donorId} onChange={(e) => setForm({ ...form, donorId: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" placeholder="e.g. 1" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Component</label>
            <select value={form.componentType} onChange={(e) => setForm({ ...form, componentType: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Donation Date</label>
            <input type="date" required value={form.donationDate} onChange={(e) => setForm({ ...form, donationDate: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Medical Officer Name</label>
            <input required value={form.screeningClearedBy} onChange={(e) => setForm({ ...form, screeningClearedBy: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" placeholder="Dr. R. Joshi" />
          </div>
          <div className="flex items-center gap-2 text-xs">
            <input type="checkbox" checked={form.clearImmediately} onChange={(e) => setForm({ ...form, clearImmediately: e.target.checked })} />
            <span>TTI Passed & Clear Immediately</span>
          </div>
          <div className="flex items-center gap-2 text-xs">
            <input type="checkbox" checked={form.autoCreateQuarantineBatch} onChange={(e) => setForm({ ...form, autoCreateQuarantineBatch: e.target.checked })} />
            <span>Auto-create Inventory Batch</span>
          </div>
          <div className="sm:col-span-2 flex justify-end">
            <button type="submit" className="px-5 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold">
              Record Donation
            </button>
          </div>
        </form>
      )}

      {donations.length === 0 ? (
        <EmptyState title="No donations recorded yet" />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Code</th>
                <th className="px-4 py-3">Donor / Hospital</th>
                <th className="px-4 py-3">Blood & Component</th>
                <th className="px-4 py-3">Date</th>
                <th className="px-4 py-3">Cleared By</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Certificate</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {donations.map((d) => (
                <tr key={d.id}>
                  <td className="px-4 py-3 font-mono text-xs">{d.donationCode}</td>
                  <td className="px-4 py-3">
                    <div className="font-semibold text-slate-800">{d.donorName} ({d.donorCode})</div>
                    <div className="text-xs text-slate-500">{d.hospitalName}</div>
                  </td>
                  <td className="px-4 py-3 font-semibold text-red-600">{formatBloodGroup(d.bloodGroup)} • {d.componentType}</td>
                  <td className="px-4 py-3">{d.donationDate}</td>
                  <td className="px-4 py-3 text-xs">{d.screeningClearedBy}</td>
                  <td className="px-4 py-3"><StatusBadge status={d.status} /></td>
                  <td className="px-4 py-3">
                    {d.certificateNumber ? (
                      <span className="font-mono text-xs text-emerald-700 font-semibold">{d.certificateNumber}</span>
                    ) : isHospital && d.status === 'TESTING_QUARANTINE' ? (
                      <button
                        onClick={() => clearDonation(d.id)}
                        className="text-xs px-2.5 py-1 rounded bg-emerald-600 text-white font-semibold"
                      >
                        Clear & Issue Cert
                      </button>
                    ) : '—'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
