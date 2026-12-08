import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, Search, ShieldX } from 'lucide-react';
import { rewardCertApi } from '../../api/endpoints';
import { ErrorBanner } from '../../components/common/UiComponents';
import { extractApiError, formatBloodGroup, formatDate } from '../../utils/formatters';

export default function CertificateVerifyPage() {
  const [hash, setHash] = useState('');
  const [cert, setCert] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const verify = async (e) => {
    e.preventDefault();
    if (!hash.trim()) return;
    setError('');
    setCert(null);
    setLoading(true);
    try {
      const res = await rewardCertApi.verifyCertificate(hash.trim());
      setCert(res.data);
    } catch (err) {
      setError(extractApiError(err, 'Certificate not found'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 py-14 px-4">
      <div className="max-w-lg mx-auto bg-white rounded-2xl border border-slate-200 shadow-sm p-8 space-y-5">
        <div className="flex items-center justify-between">
          <h1 className="text-lg font-bold text-slate-900">Verify Digital Certificate</h1>
          <Link to="/" className="text-xs font-semibold text-red-600 hover:underline">Home</Link>
        </div>
        <p className="text-xs text-slate-500">
          Enter the SHA-256 verification hash printed on a HemoConnect donation certificate or scanned from its QR code.
        </p>

        <form onSubmit={verify} className="flex gap-2">
          <input
            value={hash}
            onChange={(e) => setHash(e.target.value)}
            placeholder="Paste verification hash..."
            className="flex-1 px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <button
            type="submit"
            disabled={loading}
            className="px-4 py-2 rounded-lg bg-red-600 text-white text-sm font-semibold inline-flex items-center gap-1.5"
          >
            <Search className="w-4 h-4" /> Verify
          </button>
        </form>

        {error && <ErrorBanner message={error} />}

        {cert && (
          <div className={`p-4 rounded-xl border ${cert.revoked ? 'bg-red-50 border-red-200' : 'bg-emerald-50 border-emerald-200'}`}>
            <div className="flex items-center gap-2 font-bold text-sm">
              {cert.revoked ? (
                <><ShieldX className="w-5 h-5 text-red-600" /> Certificate Revoked</>
              ) : (
                <><CheckCircle2 className="w-5 h-5 text-emerald-600" /> Authentic HemoConnect Certificate</>
              )}
            </div>
            <dl className="mt-3 text-xs space-y-1.5 text-slate-700">
              <div><strong>Certificate #:</strong> {cert.certificateNumber}</div>
              <div><strong>Donor:</strong> {cert.donorName} ({cert.donorCode})</div>
              <div><strong>Blood Group / Component:</strong> {formatBloodGroup(cert.bloodGroup)} • {cert.componentType}</div>
              <div><strong>Hospital:</strong> {cert.hospitalName}</div>
              <div><strong>Donation Date:</strong> {formatDate(cert.donationDate)}</div>
              <div><strong>Cleared By:</strong> {cert.issuedBy}</div>
            </dl>
          </div>
        )}
      </div>
    </div>
  );
}
