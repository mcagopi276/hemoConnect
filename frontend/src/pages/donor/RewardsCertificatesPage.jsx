import React, { useEffect, useState } from 'react';
import { Award, BadgeCheck, Copy } from 'lucide-react';
import toast from 'react-hot-toast';
import { rewardCertApi } from '../../api/endpoints';
import { EmptyState, ErrorBanner, KpiCard, LoadingSpinner } from '../../components/common/UiComponents';
import { extractApiError, formatBloodGroup, formatDate, formatDateTime } from '../../utils/formatters';

export default function RewardsCertificatesPage() {
  const [rewards, setRewards] = useState(null);
  const [certs, setCerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([rewardCertApi.myRewards(), rewardCertApi.myCertificates({ page: 0, size: 20 })])
      .then(([rRes, cRes]) => {
        setRewards(rRes.data);
        setCerts(cRes.data.content || []);
      })
      .catch((err) => setError(extractApiError(err, 'Failed to load rewards & certificates')))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  let badges = [];
  try {
    badges = JSON.parse(rewards?.badgesJson || '[]');
  } catch {
    badges = [];
  }

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Rewards, Badges & Verified Certificates</h2>
      {error && <ErrorBanner message={error} />}

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <KpiCard title="Available Points" value={rewards?.totalPoints ?? 0} subtitle={`Lifetime: ${rewards?.lifetimePoints ?? 0}`} icon={Award} accent="amber" />
        <KpiCard title="Donor Tier" value={rewards?.currentTier || 'BRONZE'} subtitle={`Streak: ${rewards?.streakCount ?? 0} cleared donation(s)`} icon={BadgeCheck} accent="emerald" />
        <KpiCard title="Certificates Earned" value={certs.length} subtitle="SHA-256 QR verifiable" icon={BadgeCheck} accent="crimson" />
      </div>

      {/* Badges */}
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
        <h3 className="font-bold text-slate-900 mb-3">Earned Badges</h3>
        {badges.length === 0 ? (
          <p className="text-xs text-slate-500">Complete your first cleared donation to earn your First Drop badge.</p>
        ) : (
          <div className="flex flex-wrap gap-3">
            {badges.map((b) => (
              <div key={b.code} className="px-3.5 py-2 rounded-lg bg-amber-50 border border-amber-200 text-xs">
                <p className="font-bold text-amber-900">{b.name}</p>
                <p className="text-[11px] text-amber-700">Earned {b.earnedAt}</p>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Digital Certificates */}
      <div className="space-y-3">
        <h3 className="font-bold text-slate-900">Digital Donation Certificates</h3>
        {certs.length === 0 ? (
          <EmptyState title="No certificates issued yet" description="Certificates are generated automatically once a hospital marks your donation as CLEARED." />
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {certs.map((c) => (
              <div key={c.id} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex gap-4 items-center">
                {c.qrImageBase64DataUrl && (
                  <img src={c.qrImageBase64DataUrl} alt={c.certificateNumber} className="w-28 h-28 border rounded-lg p-1 shrink-0" />
                )}
                <div className="min-w-0 space-y-1 text-xs">
                  <p className="font-bold text-sm text-slate-900">{c.certificateNumber}</p>
                  <p className="text-slate-600">{c.hospitalName}</p>
                  <p className="text-red-600 font-semibold">{formatBloodGroup(c.bloodGroup)} • {c.componentType}</p>
                  <p className="text-slate-500">Donated: {formatDate(c.donationDate)}</p>
                  <button
                    type="button"
                    onClick={async () => {
                      try {
                        if (!navigator.clipboard?.writeText) {
                          throw new Error('Clipboard API unavailable');
                        }
                        await navigator.clipboard.writeText(c.verificationHash);
                        toast.success('Verification hash copied!');
                      } catch {
                        toast.error(`Copy blocked by browser; hash: ${c.verificationHash}`);
                      }
                    }}
                    className="inline-flex items-center gap-1 text-slate-700 font-semibold hover:text-red-600 pt-1"
                  >
                    <Copy className="w-3.5 h-3.5" /> Copy Verification Hash
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Point Transactions */}
      {rewards?.recentTransactions?.length > 0 && (
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="font-bold text-slate-900 mb-3">Points History</h3>
          <div className="divide-y divide-slate-100 text-xs">
            {rewards.recentTransactions.map((tx) => (
              <div key={tx.id} className="py-2.5 flex justify-between items-center">
                <div>
                  <p className="font-semibold text-slate-800">{tx.description}</p>
                  <p className="text-slate-400">{formatDateTime(tx.createdAt)}</p>
                </div>
                <span className="font-bold text-emerald-700">+{tx.pointsDelta} pts</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
