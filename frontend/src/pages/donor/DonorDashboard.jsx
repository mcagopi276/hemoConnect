import React, { useEffect, useState } from 'react';
import { Award, CalendarCheck, Droplets, HeartHandshake, Siren } from 'lucide-react';
import toast from 'react-hot-toast';
import { appointmentApi, donorApi, requestApi, rewardCertApi } from '../../api/endpoints';
import {
  EmptyState,
  ErrorBanner,
  KpiCard,
  LoadingSpinner,
  SafetyDisclaimerBanner,
  StatusBadge,
} from '../../components/common/UiComponents';
import { extractApiError, formatBloodGroup, formatDate } from '../../utils/formatters';

export default function DonorDashboard() {
  const [profile, setProfile] = useState(null);
  const [alerts, setAlerts] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [rewards, setRewards] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const [pRes, mRes, aRes, rRes] = await Promise.all([
        donorApi.getProfile(),
        requestApi.getMyAlerts({ page: 0, size: 5 }),
        appointmentApi.myAppointments({ page: 0, size: 5 }),
        rewardCertApi.myRewards(),
      ]);
      setProfile(pRes.data);
      setAlerts(mRes.data.content || []);
      setAppointments(aRes.data.content || []);
      setRewards(rRes.data);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load donor dashboard'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const toggleAvailability = async () => {
    try {
      const res = await donorApi.updateAvailability({
        available: !profile.available,
        emergencyOptIn: profile.emergencyOptIn,
      });
      setProfile(res.data);
      toast.success(res.data.available ? 'Marked as Available' : 'Marked as Unavailable');
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const respondMatch = async (matchId, accepted) => {
    try {
      await requestApi.respondToMatch(matchId, {
        accepted,
        note: accepted ? 'Accepted via Donor Dashboard' : 'Unavailable at this moment',
      });
      toast.success(accepted ? 'Match accepted! Contact shared with hospital.' : 'Match declined.');
      loadData();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900">Donor Dashboard</h2>
          <p className="text-xs text-slate-500">
            Donor ID: <span className="font-semibold text-slate-700">{profile?.donorCode}</span> • Screening:{' '}
            <StatusBadge status={profile?.screeningStatus} />
          </p>
        </div>
        {profile && (
          <button
            onClick={toggleAvailability}
            className={`px-4 py-2 rounded-lg text-sm font-semibold transition ${
              profile.available
                ? 'bg-emerald-600 hover:bg-emerald-700 text-white'
                : 'bg-slate-200 hover:bg-slate-300 text-slate-800'
            }`}
          >
            {profile.available ? 'Available for Donation' : 'Currently Unavailable'}
          </button>
        )}
      </div>

      <SafetyDisclaimerBanner />
      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <KpiCard
          title="Blood Group"
          value={formatBloodGroup(profile?.bloodGroup)}
          subtitle={`Gap filter: ${profile?.configuredGapDays || 90} days`}
          icon={Droplets}
          accent="crimson"
        />
        <KpiCard
          title="Total Donations"
          value={profile?.totalDonations ?? 0}
          subtitle={`Next prototype date: ${formatDate(profile?.nextEligibleDate)}`}
          icon={HeartHandshake}
          accent="emerald"
        />
        <KpiCard
          title="Reward Points"
          value={rewards?.totalPoints ?? 0}
          subtitle={`Tier: ${rewards?.currentTier || 'BRONZE'}`}
          icon={Award}
          accent="amber"
        />
        <KpiCard
          title="Active Appointments"
          value={appointments.filter((a) => ['SCHEDULED', 'CONFIRMED'].includes(a.status)).length}
          subtitle="Duplicate-safe booking"
          icon={CalendarCheck}
          accent="navy"
        />
      </div>

      {/* Emergency Match Alerts */}
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-4">
        <div className="flex items-center gap-2">
          <Siren className="w-5 h-5 text-red-600" />
          <h3 className="font-bold text-slate-900">Emergency & Matched Requests</h3>
        </div>
        {alerts.length === 0 ? (
          <EmptyState title="No emergency match alerts" description="You will be notified immediately if a nearby hospital matches your blood component." />
        ) : (
          <div className="divide-y divide-slate-100">
            {alerts.map((m) => (
              <div key={m.id} className="py-3.5 flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-bold text-sm text-slate-900">{m.hospitalName}</span>
                    <StatusBadge status={m.urgencyLevel} />
                    <StatusBadge status={m.matchStatus} />
                  </div>
                  <p className="text-xs text-slate-600 mt-1">
                    Request {m.requestCode} • {formatBloodGroup(m.requestedBloodGroup)} {m.componentType} •{' '}
                    {m.distanceKm} km away • Match Score: <strong>{m.totalMatchScore}%</strong>
                  </p>
                </div>
                {['NOTIFIED', 'RECOMMENDED'].includes(m.matchStatus) && (
                  <div className="flex gap-2">
                    <button
                      onClick={() => respondMatch(m.id, true)}
                      className="px-3.5 py-1.5 rounded-lg bg-red-600 hover:bg-red-700 text-white text-xs font-semibold"
                    >
                      Accept & Share Contact
                    </button>
                    <button
                      onClick={() => respondMatch(m.id, false)}
                      className="px-3.5 py-1.5 rounded-lg border border-slate-300 hover:bg-slate-50 text-xs font-semibold"
                    >
                      Decline
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
