import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { authApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { ErrorBanner } from '../../components/common/UiComponents';
import { extractApiError } from '../../utils/formatters';

export default function HospitalRegisterPage() {
  const { saveSession } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    hospitalName: '',
    registrationNumber: '',
    hospitalType: 'PRIVATE',
    hasBloodBank: true,
    emergencyPhone: '',
    addressLine: '',
    city: 'Pune',
    state: 'Maharashtra',
    postalCode: '411004',
    latitude: '18.516726',
    longitude: '73.841520',
    lowStockThresholdUnits: 5,
  });

  const handleChange = (e) => {
    const val = e.target.type === 'checkbox' ? e.target.checked : e.target.value;
    setForm({ ...form, [e.target.name]: val });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const res = await authApi.registerHospital({
        ...form,
        latitude: Number(form.latitude),
        longitude: Number(form.longitude),
        lowStockThresholdUnits: Number(form.lowStockThresholdUnits),
      });
      saveSession(res.data);
      toast.success('Hospital registered! Awaiting Admin verification.');
      navigate('/hospital/dashboard');
    } catch (err) {
      setError(extractApiError(err, 'Hospital registration failed'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 py-10 px-4">
      <div className="max-w-2xl mx-auto bg-white rounded-2xl border border-slate-200 shadow-sm p-8 space-y-5">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-xl font-bold text-slate-900">Hospital / Blood Bank Registration</h1>
            <p className="text-xs text-slate-500">Requires Administrator license verification before raising requests</p>
          </div>
          <Link to="/login" className="text-xs font-semibold text-red-600 hover:underline">Sign In</Link>
        </div>

        {error && <ErrorBanner message={error} />}

        <form onSubmit={handleSubmit} className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Medical Officer / Contact Name</label>
            <input name="fullName" required value={form.fullName} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Official Email</label>
            <input name="email" type="email" required value={form.email} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Password (min 8 chars)</label>
            <input name="password" type="password" minLength={8} required value={form.password} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Contact Phone</label>
            <input name="phone" required value={form.phone} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Hospital / Blood Bank Name</label>
            <input name="hospitalName" required value={form.hospitalName} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">License / Registration Number</label>
            <input name="registrationNumber" required value={form.registrationNumber} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Facility Type</label>
            <select name="hospitalType" value={form.hospitalType} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              <option value="GOVERNMENT">Government</option>
              <option value="PRIVATE">Private</option>
              <option value="CHARITABLE">Charitable</option>
              <option value="BLOOD_BANK">Licensed Blood Bank</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">24x7 Emergency Phone</label>
            <input name="emergencyPhone" required value={form.emergencyPhone} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Low-Stock Alert Threshold (Units)</label>
            <input name="lowStockThresholdUnits" type="number" min="1" max="50" value={form.lowStockThresholdUnits} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Address</label>
            <input name="addressLine" required value={form.addressLine} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">City</label>
            <input name="city" required value={form.city} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">State</label>
            <input name="state" required value={form.state} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Postal Code</label>
            <input name="postalCode" required value={form.postalCode} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="flex items-center gap-2 pt-5">
            <input type="checkbox" id="hasBloodBank" name="hasBloodBank" checked={form.hasBloodBank} onChange={handleChange} />
            <label htmlFor="hasBloodBank" className="text-xs font-semibold text-slate-700">Has Licensed Blood Bank Storage</label>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Latitude</label>
            <input name="latitude" type="number" step="0.000001" required value={form.latitude} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Longitude</label>
            <input name="longitude" type="number" step="0.000001" required value={form.longitude} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>

          <div className="sm:col-span-2 pt-2">
            <button
              type="submit"
              disabled={submitting}
              className="w-full py-2.5 rounded-lg bg-slate-900 hover:bg-slate-800 text-white font-semibold text-sm disabled:opacity-60"
            >
              {submitting ? 'Submitting Registration...' : 'Submit Hospital Registration'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
