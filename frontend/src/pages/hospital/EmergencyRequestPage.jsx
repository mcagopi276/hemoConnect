import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { requestApi } from '../../api/endpoints';
import { ErrorBanner, SafetyDisclaimerBanner, StatusBadge } from '../../components/common/UiComponents';
import { BLOOD_GROUPS, COMPONENT_TYPES, extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function EmergencyRequestPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    bloodGroup: 'O_NEG',
    componentType: 'PRBC',
    unitsRequired: 2,
    urgencyLevel: 'CRITICAL',
    searchRadiusKm: 10,
    patientReferenceCode: '',
    clinicalIndication: '',
    requiredBy: new Date(Date.now() + 6 * 3600 * 1000).toISOString().slice(0, 16),
  });
  const [rules, setRules] = useState([]);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    requestApi.getCompatibility(form.componentType).then((res) => setRules(res.data || [])).catch(() => {});
  }, [form.componentType]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      const res = await requestApi.create({
        ...form,
        unitsRequired: Number(form.unitsRequired),
        searchRadiusKm: Number(form.searchRadiusKm),
        requiredBy: form.requiredBy.length === 16 ? `${form.requiredBy}:00` : form.requiredBy,
      });
      toast.success(`Request ${res.data.requestCode} raised! ${res.data.matchedDonorsCount} compatible donor(s) matched.`);
      navigate('/hospital/requests');
    } catch (err) {
      setError(extractApiError(err, 'Failed to raise blood request'));
    } finally {
      setSubmitting(false);
    }
  };

  const recipientRules = rules.filter((r) => r.recipientBloodGroup === form.bloodGroup);

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Raise Emergency Blood Request</h2>
      <SafetyDisclaimerBanner />
      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <form onSubmit={handleSubmit} className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-6 shadow-sm grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Recipient Blood Group</label>
            <select value={form.bloodGroup} onChange={(e) => setForm({ ...form, bloodGroup: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Blood Component</label>
            <select value={form.componentType} onChange={(e) => setForm({ ...form, componentType: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Units Required</label>
            <input type="number" min="1" max="50" required value={form.unitsRequired} onChange={(e) => setForm({ ...form, unitsRequired: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Urgency Level</label>
            <select value={form.urgencyLevel} onChange={(e) => setForm({ ...form, urgencyLevel: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              <option value="CRITICAL">CRITICAL (2h response timer)</option>
              <option value="URGENT">URGENT (6h response timer)</option>
              <option value="NORMAL">NORMAL (24h response timer)</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Initial Search Radius</label>
            <select value={form.searchRadiusKm} onChange={(e) => setForm({ ...form, searchRadiusKm: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              <option value="5">5 km</option>
              <option value="10">10 km</option>
              <option value="25">25 km</option>
              <option value="50">50 km</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Required By</label>
            <input type="datetime-local" required value={form.requiredBy} onChange={(e) => setForm({ ...form, requiredBy: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Synthetic Case Reference (No PII)</label>
            <input value={form.patientReferenceCode} onChange={(e) => setForm({ ...form, patientReferenceCode: e.target.value })} placeholder="SYN-CASE-9001" className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Clinical Indication</label>
            <input value={form.clinicalIndication} onChange={(e) => setForm({ ...form, clinicalIndication: e.target.value })} placeholder="Acute hemorrhage / surgery" className="w-full px-3 py-2 border rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2 pt-2">
            <button type="submit" disabled={submitting} className="w-full py-2.5 rounded-lg bg-red-600 hover:bg-red-700 text-white font-semibold text-sm disabled:opacity-60">
              {submitting ? 'Matching & Broadcasting Alerts...' : 'Submit Request & Match Donors'}
            </button>
          </div>
        </form>

        {/* Component Compatibility Preview */}
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-3">
          <h3 className="font-bold text-sm text-slate-900">
            Validated {form.componentType} Rules for {formatBloodGroup(form.bloodGroup)}
          </h3>
          <p className="text-xs text-slate-500">
            Donor recommendations strictly use component-specific blood-bank rules:
          </p>
          <div className="space-y-2 max-h-72 overflow-y-auto">
            {recipientRules.map((r) => (
              <div key={r.id} className="p-2.5 rounded-lg bg-slate-50 border border-slate-200 text-xs">
                <div className="flex items-center justify-between">
                  <span className="font-bold text-red-600">Donor {formatBloodGroup(r.donorBloodGroup)}</span>
                  <StatusBadge status={r.compatibilityLevel} />
                </div>
                <p className="text-slate-600 mt-1">{r.clinicalNotes}</p>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
