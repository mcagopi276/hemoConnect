import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { authApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { ErrorBanner, SafetyDisclaimerBanner } from '../../components/common/UiComponents';
import { BLOOD_GROUPS, extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function DonorRegisterPage() {
  const { saveSession } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    bloodGroup: 'O_POS',
    dateOfBirth: '1999-01-15',
    gender: 'MALE',
    weightKg: '65',
    addressLine: '',
    city: 'Pune',
    state: 'Maharashtra',
    postalCode: '411004',
    latitude: '18.5204',
    longitude: '73.8567',
    lastDonationDate: '',
  });

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const payload = {
        ...form,
        weightKg: Number(form.weightKg),
        latitude: Number(form.latitude),
        longitude: Number(form.longitude),
        lastDonationDate: form.lastDonationDate || null,
      };
      const res = await authApi.registerDonor(payload);
      saveSession(res.data);
      toast.success('Donor account created!');
      navigate('/donor/dashboard');
    } catch (err) {
      setError(extractApiError(err, 'Registration failed'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 py-10 px-4">
      <div className="max-w-2xl mx-auto bg-white rounded-2xl border border-slate-200 shadow-sm p-8 space-y-5">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-xl font-bold text-slate-900">Donor Registration</h1>
            <p className="text-xs text-slate-500">Join HemoConnect voluntary donor network</p>
          </div>
          <Link to="/login" className="text-xs font-semibold text-red-600 hover:underline">
            Already registered? Sign In
          </Link>
        </div>

        <SafetyDisclaimerBanner />
        {error && <ErrorBanner message={error} />}

        <form onSubmit={handleSubmit} className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Full Name</label>
            <input name="fullName" required value={form.fullName} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Email</label>
            <input name="email" type="email" required value={form.email} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Password (min 8 chars)</label>
            <input name="password" type="password" minLength={8} required value={form.password} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Phone (+91...)</label>
            <input name="phone" required value={form.phone} onChange={handleChange} placeholder="+919800001234" className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Blood Group</label>
            <select name="bloodGroup" value={form.bloodGroup} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              {BLOOD_GROUPS.map((bg) => (
                <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Date of Birth</label>
            <input name="dateOfBirth" type="date" required value={form.dateOfBirth} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Gender</label>
            <select name="gender" value={form.gender} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              <option value="MALE">Male</option>
              <option value="FEMALE">Female</option>
              <option value="OTHER">Other</option>
              <option value="PREFER_NOT_TO_SAY">Prefer not to say</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Weight (kg)</label>
            <input name="weightKg" type="number" min="45" max="250" step="0.5" required value={form.weightKg} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Address Line (kept private)</label>
            <input name="addressLine" value={form.addressLine} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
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
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Last Donation Date (optional)</label>
            <input name="lastDonationDate" type="date" value={form.lastDonationDate} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Latitude (auto-masked on maps)</label>
            <input name="latitude" type="number" step="0.000001" required value={form.latitude} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Longitude (auto-masked on maps)</label>
            <input name="longitude" type="number" step="0.000001" required value={form.longitude} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>

          <div className="sm:col-span-2 pt-2">
            <button
              type="submit"
              disabled={submitting}
              className="w-full py-2.5 rounded-lg bg-red-600 hover:bg-red-700 text-white font-semibold text-sm disabled:opacity-60"
            >
              {submitting ? 'Creating Donor Account...' : 'Create Donor Account'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
