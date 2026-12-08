import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { adminApi } from '../../api/endpoints';
import { ErrorBanner, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { extractApiError, formatDateTime } from '../../utils/formatters';

export default function UserHospitalManagementPage() {
  const [tab, setTab] = useState('hospitals');
  const [hospitals, setHospitals] = useState([]);
  const [users, setUsers] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [loginHistory, setLoginHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    try {
      const [hRes, uRes, aRes, lRes] = await Promise.all([
        adminApi.listHospitals({ page: 0, size: 30 }),
        adminApi.listUsers({ page: 0, size: 30 }),
        adminApi.auditLogs({ page: 0, size: 30 }),
        adminApi.loginHistory({ page: 0, size: 30 }),
      ]);
      setHospitals(hRes.data.content || []);
      setUsers(uRes.data.content || []);
      setAuditLogs(aRes.data.content || []);
      setLoginHistory(lRes.data.content || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load admin governance data'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const verifyHospital = async (id, verificationStatus) => {
    try {
      await adminApi.verifyHospital(id, {
        verificationStatus,
        rejectionReason: verificationStatus === 'REJECTED' ? 'License verification failed' : undefined,
      });
      toast.success(`Hospital updated to ${verificationStatus}`);
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const toggleUserStatus = async (u) => {
    const next = u.accountStatus === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    try {
      await adminApi.updateUserStatus(u.id, { accountStatus: next, reason: 'Admin panel toggle' });
      toast.success(`User updated to ${next}`);
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h2 className="text-xl font-bold text-slate-900">User, Hospital Verification & Security Audit</h2>
        <div className="flex flex-wrap gap-2">
          {[
            { id: 'hospitals', label: `Hospitals (${hospitals.length})` },
            { id: 'users', label: `Users (${users.length})` },
            { id: 'audit', label: `Audit Logs (${auditLogs.length})` },
            { id: 'logins', label: `Login History (${loginHistory.length})` },
          ].map((t) => (
            <button
              key={t.id}
              onClick={() => setTab(t.id)}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold ${
                tab === t.id ? 'bg-slate-900 text-white' : 'bg-white border border-slate-200 text-slate-700'
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>
      </div>

      {error && <ErrorBanner message={error} />}

      {tab === 'hospitals' && (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Hospital</th>
                <th className="px-4 py-3">License #</th>
                <th className="px-4 py-3">City</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {hospitals.length === 0 ? (
                <tr><td colSpan={5} className="px-4 py-6 text-center text-xs text-slate-500">No hospitals registered yet.</td></tr>
              ) : (
                hospitals.map((h) => (
                  <tr key={h.id}>
                    <td className="px-4 py-3">
                      <div className="font-semibold text-slate-900">{h.hospitalName}</div>
                      <div className="text-xs text-slate-500">{h.email} • {h.emergencyPhone}</div>
                    </td>
                    <td className="px-4 py-3 font-mono text-xs">{h.registrationNumber}</td>
                    <td className="px-4 py-3">{h.city}</td>
                    <td className="px-4 py-3"><StatusBadge status={h.verificationStatus} /></td>
                    <td className="px-4 py-3 space-x-2">
                      {h.verificationStatus !== 'VERIFIED' && (
                        <button onClick={() => verifyHospital(h.id, 'VERIFIED')} className="text-xs px-2.5 py-1 rounded bg-emerald-600 text-white font-semibold">Approve</button>
                      )}
                      {h.verificationStatus === 'PENDING' && (
                        <button onClick={() => verifyHospital(h.id, 'REJECTED')} className="text-xs px-2.5 py-1 rounded bg-red-600 text-white font-semibold">Reject</button>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'users' && (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Name & Email</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Last Login</th>
                <th className="px-4 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {users.length === 0 ? (
                <tr><td colSpan={5} className="px-4 py-6 text-center text-xs text-slate-500">No users found.</td></tr>
              ) : (
                users.map((u) => (
                  <tr key={u.id}>
                    <td className="px-4 py-3">
                      <div className="font-semibold">{u.fullName}</div>
                      <div className="text-xs text-slate-500">{u.email}</div>
                    </td>
                    <td className="px-4 py-3 text-xs font-semibold">{u.role}</td>
                    <td className="px-4 py-3"><StatusBadge status={u.accountStatus} /></td>
                    <td className="px-4 py-3 text-xs">{formatDateTime(u.lastLoginAt)}</td>
                    <td className="px-4 py-3">
                      {u.role !== 'ADMIN' && (
                        <button onClick={() => toggleUserStatus(u)} className="text-xs px-2.5 py-1 rounded border font-semibold">
                          {u.accountStatus === 'ACTIVE' ? 'Suspend' : 'Activate'}
                        </button>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'audit' && (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-xs text-left">
            <thead className="bg-slate-50 uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Action</th>
                <th className="px-4 py-3">Actor</th>
                <th className="px-4 py-3">Entity</th>
                <th className="px-4 py-3">Severity</th>
                <th className="px-4 py-3">Time</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {auditLogs.length === 0 ? (
                <tr><td colSpan={5} className="px-4 py-6 text-center text-xs text-slate-500">No audit logs recorded yet.</td></tr>
              ) : (
                auditLogs.map((a) => (
                  <tr key={a.id}>
                    <td className="px-4 py-2.5 font-semibold">{a.action}</td>
                    <td className="px-4 py-2.5">{a.actorEmail || a.actorRole}</td>
                    <td className="px-4 py-2.5">{a.entityType} #{a.entityId}</td>
                    <td className="px-4 py-2.5"><StatusBadge status={a.severity} /></td>
                    <td className="px-4 py-2.5">{formatDateTime(a.createdAt)}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'logins' && (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-xs text-left">
            <thead className="bg-slate-50 uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">IP</th>
                <th className="px-4 py-3">Suspicious</th>
                <th className="px-4 py-3">Time</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {loginHistory.length === 0 ? (
                <tr><td colSpan={5} className="px-4 py-6 text-center text-xs text-slate-500">No login history recorded yet.</td></tr>
              ) : (
                loginHistory.map((l) => (
                  <tr key={l.id} className={l.suspiciousFlag ? 'bg-red-50/40' : ''}>
                    <td className="px-4 py-2.5 font-semibold">{l.attemptedEmail}</td>
                    <td className="px-4 py-2.5"><StatusBadge status={l.loginStatus} /></td>
                    <td className="px-4 py-2.5 font-mono">{l.ipAddress}</td>
                    <td className="px-4 py-2.5">{l.suspiciousFlag ? <StatusBadge status="SECURITY_ALERT" /> : 'No'}</td>
                    <td className="px-4 py-2.5">{formatDateTime(l.createdAt)}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
