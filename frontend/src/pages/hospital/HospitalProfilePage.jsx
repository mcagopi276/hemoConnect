import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Building2 } from 'lucide-react';
import { hospitalApi } from '../../api/endpoints';
import { ErrorBanner, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { extractApiError } from '../../utils/formatters';

export default function HospitalProfilePage() {
  const [hospital, setHospital] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    contactPersonName: '',
    emergencyPhone: '',
    addressLine: '',
    city: '',
    state: '',
    postalCode: '',
    latitude: '',
    longitude: '',
    lowStockThresholdUnits: 5,
  });

  useEffect(() => {
    hospitalApi
      .getMyProfile()
      .then((res) => {
        const h = res.data;
        setHospital(h);
        setForm({
          contactPersonName: h.contactPersonName || '',
          emergencyPhone: h.emergencyPhone || '',
          addressLine: h.addressLine || '',
          city: h.city || '',
          state: h.state || '',
          postalCode: h.postalCode || '',
          latitude: h.latitude ?? '',
          longitude: h.longitude ?? '',
          lowStockThresholdUnits: h.lowStockThresholdUnits ?? 5,
        });
      })
      .catch((err) => setError(extractApiError(err, 'Failed to load hospital profile')))
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const res = await hospitalApi.updateMyProfile({
        ...form,
        latitude: Number(form.latitude),
        longitude: Number(form.longitude),
        lowStockThresholdUnits: Number(form.lowStockThresholdUnits),
      });
      setHospital(res.data);
      toast.success('Hospital profile updated!');
    } catch (err) {
      setError(extractApiError(err, 'Failed to update hospital profile'));
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900">Hospital / Blood Bank Profile</h2>
          <p className="text-xs text-slate-500">Manage facility contact details, coordinates, and low-stock alert thresholds</p>
        </div>
        {hospital && <StatusBadge status={hospital.verificationStatus} />}
      </div>

      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm space-y-3">
          <div className="w-11 h-11 rounded-lg bg-slate-900 text-white flex items-center justify-center">
            <Building2 className="w-5 h-5" />
          </div>
          <h3 className="font-bold text-slate-900">{hospital?.hospitalName}</h3>
          <p className="font-mono text-xs text-slate-500">{hospital?.hospitalCode}</p>
          <div className="pt-2 border-t border-slate-100 text-xs space-y-1.5 text-slate-600">
            <div><strong>License #:</strong> {hospital?.registrationNumber}</div>
            <div><strong>Facility Type:</strong> {hospital?.hospitalType}</div>
            <div><strong>Blood Bank Storage:</strong> {hospital?.hasBloodBank ? 'Yes' : 'No'}</div>
            <div><strong>Official Email:</strong> {hospital?.email}</div>
          </div>
        </div>

        <form onSubmit={handleSave} className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-6 shadow-sm grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Contact Person Name</label>
            <input required value={form.contactPersonName} onChange={(e) => setForm({ ...form, contactPersonName: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">24x7 Emergency Phone</label>
            <input required value={form.emergencyPhone} onChange={(e) => setForm({ ...form, emergencyPhone: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Address Line</label>
            <input required value={form.addressLine} onChange={(e) => setForm({ ...form, addressLine: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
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
            <label className="block text-xs font-semibold text-slate-700 mb-1">Low-Stock Alert Threshold (Units)</label>
            <input type="number" min="1" max="50" required value={form.lowStockThresholdUnits} onChange={(e) => setForm({ ...form, lowStockThresholdUnits: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Latitude</label>
            <input type="number" step="0.000001" required value={form.latitude} onChange={(e) => setForm({ ...form, latitude: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Longitude</label>
            <input type="number" step="0.000001" required value={form.longitude} onChange={(e) => setForm({ ...form, longitude: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2 pt-2">
            <button
              type="submit"
              disabled={saving}
              className="px-6 py-2.5 rounded-lg bg-slate-900 hover:bg-slate-800 text-white text-sm font-semibold disabled:opacity-60"
            >
              {saving ? 'Saving...' : 'Save Hospital Profile'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
