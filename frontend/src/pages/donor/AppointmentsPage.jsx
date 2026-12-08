import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { appointmentApi, hospitalApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { EmptyState, ErrorBanner, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { COMPONENT_TYPES, extractApiError, formatBloodGroup } from '../../utils/formatters';

export default function AppointmentsPage() {
  const { user } = useAuth();
  const isDonor = user?.role === 'DONOR';
  const [appointments, setAppointments] = useState([]);
  const [hospitals, setHospitals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    hospitalId: '',
    appointmentDate: '',
    timeSlot: '10:00-11:00',
    componentType: 'PRBC',
    notes: '',
  });

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const apptPromise = isDonor
        ? appointmentApi.myAppointments({ page: 0, size: 30 })
        : appointmentApi.hospitalAppointments({ page: 0, size: 30 });
      const [aRes, hRes] = await Promise.all([
        apptPromise,
        isDonor ? hospitalApi.listVerified() : Promise.resolve({ data: [] }),
      ]);
      setAppointments(aRes.data.content || []);
      setHospitals(hRes.data || []);
      if (isDonor && hRes.data?.length > 0 && !form.hospitalId) {
        setForm((f) => ({ ...f, hospitalId: String(hRes.data[0].id) }));
      }
    } catch (err) {
      setError(extractApiError(err, 'Failed to load appointments'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleBook = async (e) => {
    e.preventDefault();
    try {
      await appointmentApi.book({
        ...form,
        hospitalId: Number(form.hospitalId),
      });
      toast.success('Appointment booked!');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const handleStatusChange = async (id, status) => {
    try {
      await appointmentApi.updateStatus(id, {
        status,
        reason: status === 'CANCELLED' ? 'Cancelled by user' : undefined,
      });
      toast.success(`Appointment marked ${status}`);
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Donation Appointments</h2>
      {error && <ErrorBanner message={error} />}

      {isDonor && (
        <form onSubmit={handleBook} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4 items-end">
          <div className="lg:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Verified Hospital / Blood Bank</label>
            <select
              required
              value={form.hospitalId}
              onChange={(e) => setForm({ ...form, hospitalId: e.target.value })}
              className="w-full px-3 py-2 border rounded-lg text-sm bg-white"
            >
              {hospitals.map((h) => (
                <option key={h.id} value={h.id}>{h.hospitalName} ({h.city})</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Date</label>
            <input
              type="date"
              required
              min={new Date().toISOString().slice(0, 10)}
              value={form.appointmentDate}
              onChange={(e) => setForm({ ...form, appointmentDate: e.target.value })}
              className="w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Time Slot</label>
            <select value={form.timeSlot} onChange={(e) => setForm({ ...form, timeSlot: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              <option value="09:00-10:00">09:00-10:00</option>
              <option value="10:00-11:00">10:00-11:00</option>
              <option value="11:00-12:00">11:00-12:00</option>
              <option value="14:00-15:00">14:00-15:00</option>
              <option value="16:00-17:00">16:00-17:00</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Component</label>
            <select value={form.componentType} onChange={(e) => setForm({ ...form, componentType: e.target.value })} className="w-full px-3 py-2 border rounded-lg text-sm bg-white">
              {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
          </div>
          <div className="sm:col-span-2 lg:col-span-4">
            <input
              placeholder="Optional notes (e.g., voluntary walk-in)"
              value={form.notes}
              onChange={(e) => setForm({ ...form, notes: e.target.value })}
              className="w-full px-3 py-2 border rounded-lg text-sm"
            />
          </div>
          <button type="submit" className="px-4 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold">
            Book Slot
          </button>
        </form>
      )}

      {appointments.length === 0 ? (
        <EmptyState title="No appointments found" />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
              <tr>
                <th className="px-4 py-3">Code</th>
                <th className="px-4 py-3">{isDonor ? 'Hospital' : 'Donor'}</th>
                <th className="px-4 py-3">Date & Slot</th>
                <th className="px-4 py-3">Component</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {appointments.map((a) => (
                <tr key={a.id} className="hover:bg-slate-50">
                  <td className="px-4 py-3 font-mono text-xs">{a.appointmentCode}</td>
                  <td className="px-4 py-3">
                    {isDonor ? `${a.hospitalName} (${a.hospitalCity})` : `${a.donorName} (${a.donorCode})`}
                  </td>
                  <td className="px-4 py-3">{a.appointmentDate} • {a.timeSlot}</td>
                  <td className="px-4 py-3">{a.componentType}</td>
                  <td className="px-4 py-3"><StatusBadge status={a.status} /></td>
                  <td className="px-4 py-3 space-x-2">
                    {['SCHEDULED', 'CONFIRMED'].includes(a.status) && (
                      <>
                        {!isDonor && a.status === 'SCHEDULED' && (
                          <button
                            onClick={() => handleStatusChange(a.id, 'CONFIRMED')}
                            className="text-xs px-2.5 py-1 rounded bg-emerald-600 text-white font-semibold"
                          >
                            Confirm
                          </button>
                        )}
                        <button
                          onClick={() => handleStatusChange(a.id, 'CANCELLED')}
                          className="text-xs px-2.5 py-1 rounded border border-slate-300 font-semibold"
                        >
                          Cancel
                        </button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
