import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { donorApi } from '../../api/endpoints';
import { ErrorBanner, LoadingSpinner, SafetyDisclaimerBanner, StatusBadge } from '../../components/common/UiComponents';
import { extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function DonorProfilePage() {
  const [profile, setProfile] = useState(null);
  const [qr, setQr] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    fullName: '',
    weightKg: '',
    addressLine: '',
    city: '',
    state: '',
    postalCode: '',
    latitude: '',
    longitude: '',
    available: true,
    emergencyOptIn: true,
    privacyHideExactLocation: true,
    lastDonationDate: '',
  });

  useEffect(() => {
    Promise.all([donorApi.getProfile(), donorApi.getQrCard()])
      .then(([pRes, qRes]) => {
        const p = pRes.data;
        setProfile(p);
        setQr(qRes.data);
        setForm({
          fullName: p.fullName || '',
          weightKg: p.weightKg || '',
          addressLine: p.addressLine || '',
          city: p.city || '',
          state: p.state || '',
          postalCode: p.postalCode || '',
          latitude: p.latitude || '',
          longitude: p.longitude || '',
          available: p.available,
          emergencyOptIn: p.emergencyOptIn,
          privacyHideExactLocation: p.privacyHideExactLocation,
          lastDonationDate: p.lastDonationDate || '',
        });
      })
      .catch((err) => setError(extractApiError(err, 'Failed to load profile')))
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const res = await donorApi.updateProfile({
        ...form,
        weightKg: Number(form.weightKg),
        latitude: Number(form.latitude),
        longitude: Number(form.longitude),
        lastDonationDate: form.lastDonationDate || null,
      });
      setProfile(res.data);
      toast.success('Profile updated & public map coordinates re-masked');
    } catch (err) {
      setError(extractApiError(err));
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Donor Profile & QR Donor ID</h2>
      <SafetyDisclaimerBanner />
      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* QR Card */}
        <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm text-center space-y-3">
          <div className="inline-block px-3 py-1 rounded-full bg-red-50 text-red-700 font-bold text-sm">
            {formatBloodGroup(profile?.bloodGroup)}
          </div>
          <h3 className="font-bold text-slate-900">{profile?.fullName}</h3>
          <p className="text-xs text-slate-500">{profile?.donorCode}</p>
          {qr?.qrImageBase64DataUrl && (
            <img
              src={qr.qrImageBase64DataUrl}
              alt="Donor QR ID"
              className="w-44 h-44 mx-auto border border-slate-200 rounded-lg p-2"
            />
          )}
          <p className="text-[11px] font-mono text-slate-500 break-all">{qr?.qrToken}</p>
          <div className="pt-2">
            <StatusBadge status={profile?.screeningStatus} />
          </div>
          <p className="text-[11px] text-slate-400">
            Map displays coarse coords: {profile?.approxLatitude}, {profile?.approxLongitude}
          </p>
        </div>

        {/* Profile Form */}
        <form onSubmit={handleSave} className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-6 shadow-sm grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Full Name</label>
            <input required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Weight (kg)</label>
            <input type="number" step="0.5" min="45" max="250" required value={form.weightKg} onChange={(e) => setForm({ ...form, weightKg: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Address Line (Private)</label>
            <input value={form.addressLine} onChange={(e) => setForm({ ...form, addressLine: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">City</label>
            <input required value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">State</label>
            <input required value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Postal Code</label>
            <input required value={form.postalCode} onChange={(e) => setForm({ ...form, postalCode: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Last Donation Date</label>
            <input type="date" value={form.lastDonationDate} onChange={(e) => setForm({ ...form, lastDonationDate: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Latitude</label>
            <input type="number" step="0.000001" required value={form.latitude} onChange={(e) => setForm({ ...form, latitude: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Longitude</label>
            <input type="number" step="0.000001" required value={form.longitude} onChange={(e) => setForm({ ...form, longitude: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>

          <div className="sm:col-span-2 flex flex-wrap gap-5 pt-2 text-xs font-medium text-slate-700">
            <label className="flex items-center gap-2">
              <input type="checkbox" checked={form.available} onChange={(e) => setForm({ ...form, available: e.target.checked })} />
              Available to donate
            </label>
            <label className="flex items-center gap-2">
              <input type="checkbox" checked={form.emergencyOptIn} onChange={(e) => setForm({ ...form, emergencyOptIn: e.target.checked })} />
              Receive Emergency Alerts
            </label>
            <label className="flex items-center gap-2">
              <input type="checkbox" checked={form.privacyHideExactLocation} onChange={(e) => setForm({ ...form, privacyHideExactLocation: e.target.checked })} />
              Mask exact GPS on public maps
            </label>
          </div>

          <div className="sm:col-span-2 pt-2">
            <button
              type="submit"
              disabled={saving}
              className="px-6 py-2.5 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold disabled:opacity-60"
            >
              {saving ? 'Saving...' : 'Save Profile Changes'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
