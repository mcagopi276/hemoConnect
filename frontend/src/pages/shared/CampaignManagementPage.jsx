import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { campaignApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { EmptyState, ErrorBanner, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { extractApiError, formatDateTime } from '../../utils/formatters';

export default function CampaignManagementPage() {
  const { user } = useAuth();
  const isDonor = user?.role === 'DONOR';
  const [campaigns, setCampaigns] = useState([]);
  const [myRegs, setMyRegs] = useState([]);
  const [selectedCampaign, setSelectedCampaign] = useState(null);
  const [registrations, setRegistrations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    title: '',
    description: '',
    venueName: '',
    addressLine: '',
    city: 'Pune',
    state: 'Maharashtra',
    startDatetime: new Date(Date.now() + 86400 * 1000).toISOString().slice(0, 16),
    endDatetime: new Date(Date.now() + 2 * 86400 * 1000).toISOString().slice(0, 16),
    targetUnits: 60,
  });

  const load = async () => {
    setLoading(true);
    try {
      const [cRes, rRes] = await Promise.all([
        campaignApi.list({ page: 0, size: 25 }),
        isDonor ? campaignApi.myRegistrations() : Promise.resolve({ data: [] }),
      ]);
      setCampaigns(cRes.data.content || []);
      setMyRegs(rRes.data || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load campaigns'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const createCampaign = async (e) => {
    e.preventDefault();
    try {
      await campaignApi.create({
        ...form,
        targetUnits: Number(form.targetUnits),
        startDatetime: form.startDatetime.length === 16 ? `${form.startDatetime}:00` : form.startDatetime,
        endDatetime: form.endDatetime.length === 16 ? `${form.endDatetime}:00` : form.endDatetime,
      });
      toast.success('Blood donation campaign created!');
      setForm({ ...form, title: '', description: '', venueName: '', addressLine: '' });
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const register = async (campaignId) => {
    try {
      await campaignApi.register(campaignId, '10:00-11:00');
      toast.success('Registered for campaign!');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const updateCampaignStatus = async (campaignId, status) => {
    try {
      await campaignApi.updateStatus(campaignId, status);
      toast.success(`Campaign status updated to ${status}`);
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const viewRegistrations = async (campaign) => {
    setSelectedCampaign(campaign);
    try {
      const res = await campaignApi.campaignRegistrations(campaign.id);
      setRegistrations(res.data || []);
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const updateRegStatus = async (campaignId, regId, status) => {
    try {
      await campaignApi.updateRegistrationStatus(campaignId, regId, status);
      toast.success(`Registration updated to ${status}`);
      if (selectedCampaign) await viewRegistrations(selectedCampaign);
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  const registeredIds = new Set(myRegs.map((r) => r.campaignId));

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Blood Donation Campaigns</h2>
      {error && <ErrorBanner message={error} />}

      {!isDonor && (
        <form onSubmit={createCampaign} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          <div className="sm:col-span-2 lg:col-span-4 text-sm font-bold text-slate-800">Organize New Campaign</div>
          <input required placeholder="Campaign Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} className="sm:col-span-2 px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="Venue Name" value={form.venueName} onChange={(e) => setForm({ ...form, venueName: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input type="number" min="10" max="5000" value={form.targetUnits} onChange={(e) => setForm({ ...form, targetUnits: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" placeholder="Target Units" />
          <input required placeholder="Address" value={form.addressLine} onChange={(e) => setForm({ ...form, addressLine: e.target.value })} className="sm:col-span-2 px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="City" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="State" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input type="datetime-local" required value={form.startDatetime} onChange={(e) => setForm({ ...form, startDatetime: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input type="datetime-local" required value={form.endDatetime} onChange={(e) => setForm({ ...form, endDatetime: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} className="sm:col-span-2 px-3 py-2 border rounded-lg text-sm" />
          <div className="sm:col-span-2 lg:col-span-4 flex justify-end">
            <button type="submit" className="px-5 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold">Launch Campaign</button>
          </div>
        </form>
      )}

      {campaigns.length === 0 ? (
        <EmptyState title="No blood donation campaigns available" />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {campaigns.map((c) => (
            <div key={c.id} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-col justify-between space-y-3">
              <div>
                <div className="flex items-center justify-between gap-2">
                  <span className="font-mono text-xs text-slate-500">{c.campaignCode}</span>
                  <StatusBadge status={c.status} />
                </div>
                <h3 className="font-bold text-slate-900 mt-1">{c.title}</h3>
                <p className="text-xs text-slate-600 mt-1">{c.description}</p>
                <div className="mt-3 text-xs text-slate-500 space-y-1">
                  <p><strong>Venue:</strong> {c.venueName}, {c.city}</p>
                  <p><strong>Schedule:</strong> {formatDateTime(c.startDatetime)} → {formatDateTime(c.endDatetime)}</p>
                  <p><strong>Registered:</strong> {c.registeredCount} • <strong>Collected:</strong> {c.collectedUnits}/{c.targetUnits} units</p>
                </div>
              </div>
              {isDonor && ['UPCOMING', 'ACTIVE'].includes(c.status) && (
                <div>
                  {registeredIds.has(c.id) ? (
                    <span className="inline-block text-xs font-semibold text-emerald-700 bg-emerald-50 px-3 py-1.5 rounded-lg border border-emerald-200">
                      Already Registered
                    </span>
                  ) : (
                    <button onClick={() => register(c.id)} className="px-4 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-xs font-semibold">
                      Register for Camp
                    </button>
                  )}
                </div>
              )}
              {!isDonor && (
                <div className="pt-2 border-t border-slate-100 flex flex-wrap gap-2">
                  <button
                    type="button"
                    onClick={() => viewRegistrations(c)}
                    className="px-3 py-1.5 rounded-lg bg-slate-900 text-white text-xs font-semibold"
                  >
                    Registrations ({c.registeredCount})
                  </button>
                  {c.status === 'UPCOMING' && (
                    <button
                      type="button"
                      onClick={() => updateCampaignStatus(c.id, 'ACTIVE')}
                      className="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold"
                    >
                      Activate
                    </button>
                  )}
                  {['UPCOMING', 'ACTIVE'].includes(c.status) && (
                    <>
                      <button
                        type="button"
                        onClick={() => updateCampaignStatus(c.id, 'COMPLETED')}
                        className="px-3 py-1.5 rounded-lg bg-blue-600 text-white text-xs font-semibold"
                      >
                        Complete
                      </button>
                      <button
                        type="button"
                        onClick={() => updateCampaignStatus(c.id, 'CANCELLED')}
                        className="px-3 py-1.5 rounded-lg border border-red-200 text-red-700 text-xs font-semibold"
                      >
                        Cancel
                      </button>
                    </>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {!isDonor && selectedCampaign && (
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-slate-900 text-sm">
              Campaign Registrations — {selectedCampaign.title} ({selectedCampaign.campaignCode})
            </h3>
            <button type="button" onClick={() => setSelectedCampaign(null)} className="text-xs text-slate-500 hover:underline">
              Close
            </button>
          </div>
          {registrations.length === 0 ? (
            <p className="text-xs text-slate-500">No donor registrations recorded for this campaign yet.</p>
          ) : (
            <div className="divide-y divide-slate-100 text-xs">
              {registrations.map((r) => (
                <div key={r.id} className="py-2.5 flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <span className="font-semibold text-slate-900">{r.donorName}</span> ({r.donorCode}) •{' '}
                    <span className="text-red-600 font-semibold">{r.donorBloodGroup}</span> • Slot: {r.preferredSlot}
                  </div>
                  <div className="flex items-center gap-2">
                    <StatusBadge status={r.registrationStatus} />
                    {r.registrationStatus === 'REGISTERED' && (
                      <button
                        type="button"
                        onClick={() => updateRegStatus(selectedCampaign.id, r.id, 'CHECKED_IN')}
                        className="px-2.5 py-1 rounded bg-amber-600 text-white font-semibold"
                      >
                        Check In
                      </button>
                    )}
                    {['REGISTERED', 'CHECKED_IN'].includes(r.registrationStatus) && (
                      <button
                        type="button"
                        onClick={() => updateRegStatus(selectedCampaign.id, r.id, 'DONATED')}
                        className="px-2.5 py-1 rounded bg-emerald-600 text-white font-semibold"
                      >
                        Mark Donated
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
