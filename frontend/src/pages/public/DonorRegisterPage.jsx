import React, { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { wakeBackendIfConfigured } from '../../api/axiosClient';
import { authApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { ErrorBanner, SafetyDisclaimerBanner } from '../../components/common/UiComponents';
import { SearchableSelect } from '../../components/common/SearchableSelect';
import { INDIAN_STATES, findCityDetails, getCitiesForState } from '../../data/indiaLocations';
import { BLOOD_GROUPS, extractApiError, formatBloodGroup } from '../../utils/formatters';

function calculateAgeYears(dobStr) {
  const dob = new Date(`${dobStr}T00:00:00`);
  if (Number.isNaN(dob.getTime())) return null;
  const today = new Date();
  let age = today.getFullYear() - dob.getFullYear();
  const monthDiff = today.getMonth() - dob.getMonth();
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < dob.getDate())) {
    age -= 1;
  }
  return age;
}

export default function DonorRegisterPage() {
  const { saveSession } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [coordsAutoFilled, setCoordsAutoFilled] = useState(false);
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
    state: '',
    city: '',
    postalCode: '',
    latitude: '',
    longitude: '',
    lastDonationDate: '',
  });

  const todayIso = useMemo(() => new Date().toISOString().split('T')[0], []);
  useEffect(() => {
    wakeBackendIfConfigured();
  }, []);
  const availableCities = useMemo(() => getCitiesForState(form.state), [form.state]);
  const cityNames = useMemo(() => availableCities.map((c) => c.name), [availableCities]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    if (name === 'latitude' || name === 'longitude') {
      setCoordsAutoFilled(false);
    }
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleStateChange = (newState) => {
    setForm((prev) => ({
      ...prev,
      state: newState,
      city: '',
      ...(coordsAutoFilled ? { latitude: '', longitude: '' } : {}),
    }));
    if (coordsAutoFilled) {
      setCoordsAutoFilled(false);
    }
  };

  const handleCityChange = (newCity) => {
    const details = findCityDetails(form.state, newCity);
    setForm((prev) => ({
      ...prev,
      city: newCity,
      latitude: details ? details.lat : coordsAutoFilled ? '' : prev.latitude,
      longitude: details ? details.lng : coordsAutoFilled ? '' : prev.longitude,
    }));
    setCoordsAutoFilled(Boolean(details));
  };

  const validateForm = (normalizedPhone) => {
    const fullName = form.fullName.trim();
    if (fullName.length < 2 || fullName.length > 120) {
      return 'Full name must be between 2 and 120 characters.';
    }

    const email = form.email.trim();
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      return 'Please enter a valid email address.';
    }

    if (form.password.length < 8 || form.password.length > 72) {
      return 'Password must be between 8 and 72 characters.';
    }

    if (!/^\+?[0-9]{10,15}$/.test(normalizedPhone)) {
      return 'Phone number must contain 10 to 15 digits with an optional + prefix (e.g. +919800001234).';
    }

    if (!form.dateOfBirth) {
      return 'Date of birth is required.';
    }
    const age = calculateAgeYears(form.dateOfBirth);
    if (age === null || form.dateOfBirth >= todayIso) {
      return 'Date of birth must be in the past.';
    }
    if (age < 18 || age > 65) {
      return 'Donor age must be between 18 and 65 years for initial prototype registration.';
    }

    const weight = Number(form.weightKg);
    if (!Number.isFinite(weight) || weight < 45 || weight > 250) {
      return 'Weight must be between 45 kg and 250 kg.';
    }

    if (!form.state) {
      return 'Please select a State.';
    }

    if (!form.city) {
      return 'Please select a City.';
    }

    const validCity = availableCities.some((c) => c.name === form.city);
    if (!validCity) {
      return 'Selected city does not belong to the selected state.';
    }

    const postalCode = form.postalCode.trim();
    if (!postalCode || postalCode.length > 20) {
      return 'Postal code is required (max 20 characters).';
    }

    if (form.latitude === '' || form.longitude === '') {
      return 'Latitude and Longitude are required.';
    }
    const lat = Number(form.latitude);
    const lng = Number(form.longitude);
    if (!Number.isFinite(lat) || lat < -90 || lat > 90) {
      return 'Latitude must be a valid number between -90 and 90.';
    }
    if (!Number.isFinite(lng) || lng < -180 || lng > 180) {
      return 'Longitude must be a valid number between -180 and 180.';
    }

    if (form.lastDonationDate && form.lastDonationDate > todayIso) {
      return 'Last donation date cannot be in the future.';
    }

    return '';
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    const normalizedPhone = form.phone.replace(/[\s()-]/g, '').trim();
    const validationError = validateForm(normalizedPhone);
    if (validationError) {
      setError(validationError);
      return;
    }

    setSubmitting(true);
    try {
      const payload = {
        fullName: form.fullName.trim(),
        email: form.email.trim().toLowerCase(),
        password: form.password,
        phone: normalizedPhone,
        bloodGroup: form.bloodGroup,
        dateOfBirth: form.dateOfBirth,
        gender: form.gender,
        weightKg: Number(form.weightKg),
        addressLine: form.addressLine.trim(),
        city: form.city.trim(),
        state: form.state.trim(),
        postalCode: form.postalCode.trim(),
        latitude: Number(form.latitude),
        longitude: Number(form.longitude),
        lastDonationDate: form.lastDonationDate || null,
      };
      const res = await authApi.registerDonor(payload);
      if (!res?.data?.accessToken || !res?.data?.userId) {
        throw new Error('Registration did not receive a valid confirmation from the server.');
      }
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

        <form onSubmit={handleSubmit} noValidate className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label htmlFor="fullName" className="block text-xs font-semibold text-slate-700 mb-1">Full Name</label>
            <input id="fullName" name="fullName" required minLength={2} maxLength={120} value={form.fullName} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="email" className="block text-xs font-semibold text-slate-700 mb-1">Email</label>
            <input id="email" name="email" type="email" required value={form.email} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="password" className="block text-xs font-semibold text-slate-700 mb-1">Password (min 8 chars)</label>
            <input id="password" name="password" type="password" minLength={8} maxLength={72} required value={form.password} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="phone" className="block text-xs font-semibold text-slate-700 mb-1">Phone (+91...)</label>
            <input id="phone" name="phone" required value={form.phone} onChange={handleChange} placeholder="+919800001234" className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="bloodGroup" className="block text-xs font-semibold text-slate-700 mb-1">Blood Group</label>
            <select id="bloodGroup" name="bloodGroup" value={form.bloodGroup} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              {BLOOD_GROUPS.map((bg) => (
                <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="dateOfBirth" className="block text-xs font-semibold text-slate-700 mb-1">Date of Birth</label>
            <input id="dateOfBirth" name="dateOfBirth" type="date" max={todayIso} required value={form.dateOfBirth} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="gender" className="block text-xs font-semibold text-slate-700 mb-1">Gender</label>
            <select id="gender" name="gender" value={form.gender} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              <option value="MALE">Male</option>
              <option value="FEMALE">Female</option>
              <option value="OTHER">Other</option>
              <option value="PREFER_NOT_TO_SAY">Prefer not to say</option>
            </select>
          </div>
          <div>
            <label htmlFor="weightKg" className="block text-xs font-semibold text-slate-700 mb-1">Weight (kg)</label>
            <input id="weightKg" name="weightKg" type="number" min="45" max="250" step="0.5" required value={form.weightKg} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label htmlFor="addressLine" className="block text-xs font-semibold text-slate-700 mb-1">Address Line (kept private)</label>
            <input id="addressLine" name="addressLine" value={form.addressLine} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="state" className="block text-xs font-semibold text-slate-700 mb-1">State</label>
            <SearchableSelect
              id="state"
              name="state"
              ariaLabel="State"
              value={form.state}
              options={INDIAN_STATES}
              placeholder="Select State"
              searchPlaceholder="Search state..."
              emptyMessage="No matching states found"
              disabledMessage=""
              onChange={handleStateChange}
            />
          </div>
          <div>
            <label htmlFor="city" className="block text-xs font-semibold text-slate-700 mb-1">City</label>
            <SearchableSelect
              id="city"
              name="city"
              ariaLabel="City"
              value={form.city}
              options={cityNames}
              placeholder="Select City"
              searchPlaceholder="Search city..."
              disabled={!form.state}
              disabledMessage="Select a state first to see its cities"
              emptyMessage="No matching cities found"
              onChange={handleCityChange}
            />
          </div>
          <div>
            <label htmlFor="postalCode" className="block text-xs font-semibold text-slate-700 mb-1">Postal Code</label>
            <input id="postalCode" name="postalCode" required maxLength={20} placeholder="e.g. 400001" value={form.postalCode} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="lastDonationDate" className="block text-xs font-semibold text-slate-700 mb-1">Last Donation Date (optional)</label>
            <input id="lastDonationDate" name="lastDonationDate" type="date" max={todayIso} value={form.lastDonationDate} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="latitude" className="block text-xs font-semibold text-slate-700 mb-1">Latitude (auto-masked on maps)</label>
            <input id="latitude" name="latitude" type="number" step="0.000001" required placeholder="Auto-filled from city" value={form.latitude} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label htmlFor="longitude" className="block text-xs font-semibold text-slate-700 mb-1">Longitude (auto-masked on maps)</label>
            <input id="longitude" name="longitude" type="number" step="0.000001" required placeholder="Auto-filled from city" value={form.longitude} onChange={handleChange} className="w-full px-3 py-2 border rounded-lg text-sm" />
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
