import React, { useEffect, useState } from 'react';
import { ArrowUpRight, Clock, PhoneCall } from 'lucide-react';
import toast from 'react-hot-toast';
import { requestApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { EmptyState, ErrorBanner, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { extractApiError, formatBloodGroup, getCountdownText } from '../../utils/formatters';

export default function RequestTrackingPage() {
  const { user } = useAuth();
  const isDonor = user?.role === 'DONOR';
  const [requests, setRequests] = useState([]);
  const [selectedReq, setSelectedReq] = useState(null);
  const [matches, setMatches] = useState([]);
  const [donorAlerts, setDonorAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const rRes = await requestApi.list({ page: 0, size: 25 });
      setRequests(rRes.data.content || []);
      if (isDonor) {
        const mRes = await requestApi.getMyAlerts({ page: 0, size: 25 });
        setDonorAlerts(mRes.data.content || []);
      }
    } catch (err) {
      setError(extractApiError(err, 'Failed to load requests'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const viewMatches = async (req) => {
    setSelectedReq(req);
    try {
      const res = await requestApi.getMatches(req.id);
      setMatches(res.data || []);
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const escalate = async (id) => {
    try {
      const res = await requestApi.escalate(id);
      toast.success(`Escalated to ${res.data.searchRadiusKm} km!`);
      load();
      if (selectedReq?.id === id) viewMatches(res.data);
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const markFulfilled = async (id) => {
    try {
      await requestApi.updateStatus(id, { status: 'FULFILLED' });
      toast.success('Request marked FULFILLED');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const respond = async (matchId, accepted) => {
    try {
      await requestApi.respondToMatch(matchId, { accepted, note: accepted ? 'Ready to donate' : 'Cannot attend' });
      toast.success(accepted ? 'Accepted!' : 'Declined');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Emergency Request Tracking & Explainable Matches</h2>
      {error && <ErrorBanner message={error} />}

      {isDonor && donorAlerts.length > 0 && (
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-3">
          <h3 className="font-bold text-slate-900">My Matched Alerts</h3>
          <div className="divide-y divide-slate-100">
            {donorAlerts.map((m) => (
              <div key={m.id} className="py-3 flex flex-wrap items-center justify-between gap-3 text-sm">
                <div>
                  <span className="font-bold text-slate-900">{m.hospitalName}</span> •{' '}
                  <span className="text-red-600 font-semibold">{formatBloodGroup(m.requestedBloodGroup)} {m.componentType}</span> •{' '}
                  <span className="text-xs text-slate-500">{m.distanceKm} km • Score {m.totalMatchScore}%</span>
                  <div className="mt-1"><StatusBadge status={m.matchStatus} /></div>
                </div>
                {['NOTIFIED', 'RECOMMENDED'].includes(m.matchStatus) && (
                  <div className="flex gap-2">
                    <button onClick={() => respond(m.id, true)} className="px-3 py-1.5 rounded bg-red-600 text-white text-xs font-semibold">Accept</button>
                    <button onClick={() => respond(m.id, false)} className="px-3 py-1.5 rounded border text-xs font-semibold">Decline</button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      )}

      {requests.length === 0 ? (
        <EmptyState title="No blood requests found" />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Request</th>
                <th className="px-4 py-3">Blood & Component</th>
                <th className="px-4 py-3">Units</th>
                <th className="px-4 py-3">Radius / Tier</th>
                <th className="px-4 py-3">Timer</th>
                <th className="px-4 py-3">Status</th>
                {!isDonor && <th className="px-4 py-3">Actions</th>}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {requests.map((r) => (
                <tr key={r.id}>
                  <td className="px-4 py-3">
                    <div className="font-mono text-xs font-semibold">{r.requestCode}</div>
                    <div className="text-xs text-slate-500">{r.hospitalName}</div>
                  </td>
                  <td className="px-4 py-3 font-bold text-red-600">
                    {formatBloodGroup(r.bloodGroup)} • {r.componentType}
                  </td>
                  <td className="px-4 py-3">{r.unitsFulfilled}/{r.unitsRequired}</td>
                  <td className="px-4 py-3 text-xs">{r.searchRadiusKm} km (Tier {r.escalationLevel})</td>
                  <td className="px-4 py-3 text-xs">
                    <span className="inline-flex items-center gap-1 text-slate-700">
                      <Clock className="w-3.5 h-3.5 text-red-600" /> {getCountdownText(r.responseDeadline)}
                    </span>
                  </td>
                  <td className="px-4 py-3 space-x-1">
                    <StatusBadge status={r.urgencyLevel} />
                    <StatusBadge status={r.status} />
                  </td>
                  {!isDonor && (
                    <td className="px-4 py-3 space-x-2 whitespace-nowrap">
                      <button onClick={() => viewMatches(r)} className="text-xs px-2.5 py-1 rounded bg-slate-900 text-white font-semibold">
                        Matches ({r.matchedDonorsCount})
                      </button>
                      {!['FULFILLED', 'CANCELLED', 'EXPIRED'].includes(r.status) && (
                        <>
                          <button onClick={() => escalate(r.id)} className="text-xs px-2.5 py-1 rounded bg-amber-600 text-white font-semibold inline-flex items-center gap-1">
                            <ArrowUpRight className="w-3 h-3" /> Escalate
                          </button>
                          <button onClick={() => markFulfilled(r.id)} className="text-xs px-2.5 py-1 rounded bg-emerald-600 text-white font-semibold">
                            Fulfill
                          </button>
                        </>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Explainable Match Drawer */}
      {selectedReq && (
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-slate-900">
              Explainable AI Donor Recommendations — {selectedReq.requestCode}
            </h3>
            <button onClick={() => setSelectedReq(null)} className="text-xs text-slate-500 hover:underline">Close</button>
          </div>
          {matches.length === 0 ? (
            <p className="text-xs text-slate-500">No eligible donors matched within {selectedReq.searchRadiusKm} km yet. Try escalating radius.</p>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {matches.map((m) => {
                let exp = {};
                try { exp = JSON.parse(m.explanationJson); } catch {}
                return (
                  <div key={m.id} className="p-4 rounded-xl border border-slate-200 bg-slate-50 space-y-2 text-xs">
                    <div className="flex items-center justify-between">
                      <span className="font-bold text-sm text-slate-900">
                        {m.donorCode} ({formatBloodGroup(m.donorBloodGroup)})
                      </span>
                      <span className="px-2 py-0.5 rounded bg-red-600 text-white font-bold">{m.totalMatchScore}% Match</span>
                    </div>
                    <div className="flex flex-wrap gap-2 items-center">
                      <StatusBadge status={m.matchStatus} />
                      <span>Distance: <strong>{m.distanceKm} km</strong></span>
                      <span>Compat: <strong>{m.compatibilityScore}</strong></span>
                      <span>Avail: <strong>{m.availabilityScore}</strong></span>
                    </div>
                    {m.contactDisclosed ? (
                      <div className="p-2 rounded bg-emerald-50 border border-emerald-200 text-emerald-900 flex items-center gap-2 font-semibold">
                        <PhoneCall className="w-3.5 h-3.5" />
                        {m.disclosedDonorName} • {m.disclosedDonorPhone}
                      </div>
                    ) : (
                      <p className="text-slate-500 italic">Contact hidden until donor accepts match.</p>
                    )}
                    {exp.disclaimer && <p className="text-[11px] text-amber-800">{exp.disclaimer}</p>}
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
