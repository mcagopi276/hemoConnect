import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { inventoryApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { EmptyState, ErrorBanner, LoadingSpinner, StatusBadge } from '../../components/common/UiComponents';
import { BLOOD_GROUPS, COMPONENT_TYPES, extractApiError, formatBloodGroup, formatDateTime } from '../../utils/formatters';

export default function BloodInventoryPage() {
  const { user } = useAuth();
  const isHospital = user?.role === 'HOSPITAL';
  const [batches, setBatches] = useState([]);
  const [movements, setMovements] = useState([]);
  const [filterBloodGroup, setFilterBloodGroup] = useState('');
  const [filterComponent, setFilterComponent] = useState('');
  const [filterStatus, setFilterStatus] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    batchNumber: '',
    bagCode: '',
    bloodGroup: 'O_POS',
    componentType: 'PRBC',
    unitsInitial: 2,
    volumeMl: 350,
    collectionDate: new Date().toISOString().slice(0, 10),
    expiryDate: new Date(Date.now() + 35 * 86400 * 1000).toISOString().slice(0, 10),
    storageTemperatureC: '4.0',
    storageUnitCode: 'REF-A1',
  });

  const load = async (statusOverride = filterStatus) => {
    setLoading(true);
    try {
      const listParams = { page: 0, size: 50 };
      if (statusOverride) listParams.status = statusOverride;
      const [bRes, mRes] = await Promise.all([
        inventoryApi.list(listParams),
        inventoryApi.movements({ page: 0, size: 15 }),
      ]);
      setBatches(bRes.data.content || []);
      setMovements(mRes.data.content || []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load inventory'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load(filterStatus);
  }, [filterStatus]);

  const filteredBatches = batches.filter((b) => {
    if (filterBloodGroup && b.bloodGroup !== filterBloodGroup) return false;
    if (filterComponent && b.componentType !== filterComponent) return false;
    return true;
  });

  const addBatch = async (e) => {
    e.preventDefault();
    try {
      await inventoryApi.addBatch({
        ...form,
        unitsInitial: Number(form.unitsInitial),
        volumeMl: Number(form.volumeMl),
        storageTemperatureC: Number(form.storageTemperatureC),
      });
      toast.success('Batch added in QUARANTINE awaiting serology clearance');
      setForm({ ...form, batchNumber: '', bagCode: '' });
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const releaseBatch = async (id, testingStatus) => {
    try {
      await inventoryApi.updateQuarantine(id, {
        testingStatus,
        reviewedBy: user.fullName || 'Blood Bank Officer',
        remarks: testingStatus === 'PASSED' ? 'TTI/NAT non-reactive' : 'Reactive hold discard',
      });
      toast.success(testingStatus === 'PASSED' ? 'Batch released to AVAILABLE' : 'Batch discarded on REACTIVE_HOLD');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  const issueUnit = async (id) => {
    try {
      await inventoryApi.issue(id, { unitsToIssue: 1, reason: 'Clinical transfusion issue' });
      toast.success('Issued 1 unit');
      load();
    } catch (err) {
      toast.error(extractApiError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-bold text-slate-900">Blood Inventory, Quarantine & Batch Ledger</h2>
      {error && <ErrorBanner message={error} />}

      <div className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm flex flex-wrap items-center justify-between gap-3">
        <div className="text-xs font-semibold text-slate-700">Filter Inventory Batches</div>
        <div className="flex flex-wrap items-center gap-2">
          <select aria-label="Filter by Blood Group" value={filterBloodGroup} onChange={(e) => setFilterBloodGroup(e.target.value)} className="px-3 py-1.5 border rounded-lg text-sm bg-white">
            <option value="">All Blood Groups</option>
            {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>)}
          </select>
          <select aria-label="Filter by Component" value={filterComponent} onChange={(e) => setFilterComponent(e.target.value)} className="px-3 py-1.5 border rounded-lg text-sm bg-white">
            <option value="">All Components</option>
            {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
          <select aria-label="Filter by Status" value={filterStatus} onChange={(e) => setFilterStatus(e.target.value)} className="px-3 py-1.5 border rounded-lg text-sm bg-white">
            <option value="">All Statuses</option>
            {['QUARANTINE', 'AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED'].map((s) => (
              <option key={s} value={s}>{s}</option>
            ))}
          </select>
          {(filterBloodGroup || filterComponent || filterStatus) && (
            <button
              type="button"
              onClick={() => {
                setFilterBloodGroup('');
                setFilterComponent('');
                setFilterStatus('');
              }}
              className="px-3 py-1.5 rounded-lg border border-slate-300 text-xs font-medium text-slate-600 hover:bg-slate-50"
            >
              Reset
            </button>
          )}
        </div>
      </div>

      {isHospital && (
        <form onSubmit={addBatch} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
          <div className="sm:col-span-2 lg:col-span-5 text-sm font-bold text-slate-800">Add New Component Batch (Starts in Quarantine)</div>
          <input required placeholder="Batch # (e.g. BCH-2026-09)" value={form.batchNumber} onChange={(e) => setForm({ ...form, batchNumber: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="Bag Code (e.g. BAG-9009)" value={form.bagCode} onChange={(e) => setForm({ ...form, bagCode: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <select value={form.bloodGroup} onChange={(e) => setForm({ ...form, bloodGroup: e.target.value })} className="px-3 py-2 border rounded-lg text-sm bg-white">
            {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{formatBloodGroup(bg)}</option>)}
          </select>
          <select value={form.componentType} onChange={(e) => setForm({ ...form, componentType: e.target.value })} className="px-3 py-2 border rounded-lg text-sm bg-white">
            {COMPONENT_TYPES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
          <input type="number" min="1" max="50" value={form.unitsInitial} onChange={(e) => setForm({ ...form, unitsInitial: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" placeholder="Units" />
          <input type="date" required value={form.collectionDate} onChange={(e) => setForm({ ...form, collectionDate: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input type="date" required value={form.expiryDate} onChange={(e) => setForm({ ...form, expiryDate: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input placeholder="Storage Unit (REF-A1)" value={form.storageUnitCode} onChange={(e) => setForm({ ...form, storageUnitCode: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input type="number" step="0.1" placeholder="Temp °C" value={form.storageTemperatureC} onChange={(e) => setForm({ ...form, storageTemperatureC: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <button type="submit" className="px-4 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white text-sm font-semibold">Add Batch</button>
        </form>
      )}

      {filteredBatches.length === 0 ? (
        <EmptyState
          title={batches.length === 0 ? 'No inventory batches found' : 'No inventory batches match selected filters'}
        />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b">
              <tr>
                <th className="px-4 py-3">Batch / Bag</th>
                <th className="px-4 py-3">Blood & Component</th>
                <th className="px-4 py-3">Units</th>
                <th className="px-4 py-3">Expiry</th>
                <th className="px-4 py-3">Testing / Status</th>
                {isHospital && <th className="px-4 py-3">Actions</th>}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filteredBatches.map((b) => (
                <tr key={b.id}>
                  <td className="px-4 py-3">
                    <div className="font-mono text-xs font-semibold">{b.batchNumber}</div>
                    <div className="text-xs text-slate-500">{b.bagCode} • {b.storageUnitCode}</div>
                  </td>
                  <td className="px-4 py-3 font-bold text-red-600">{formatBloodGroup(b.bloodGroup)} • {b.componentType}</td>
                  <td className="px-4 py-3 font-semibold">{b.unitsAvailable}/{b.unitsInitial}</td>
                  <td className="px-4 py-3 text-xs">
                    {b.expiryDate}
                    {b.expiringSoon && <span className="ml-2 text-amber-700 font-bold">(Expiring Soon!)</span>}
                  </td>
                  <td className="px-4 py-3 space-x-1">
                    <StatusBadge status={b.testingStatus} />
                    <StatusBadge status={b.status} />
                  </td>
                  {isHospital && (
                    <td className="px-4 py-3 space-x-2 whitespace-nowrap">
                      {b.status === 'QUARANTINE' && (
                        <>
                          <button onClick={() => releaseBatch(b.id, 'PASSED')} className="text-xs px-2.5 py-1 rounded bg-emerald-600 text-white font-semibold">Release</button>
                          <button onClick={() => releaseBatch(b.id, 'REACTIVE_HOLD')} className="text-xs px-2.5 py-1 rounded bg-red-600 text-white font-semibold">Discard</button>
                        </>
                      )}
                      {b.status === 'AVAILABLE' && (
                        <button onClick={() => issueUnit(b.id)} className="text-xs px-2.5 py-1 rounded bg-slate-900 text-white font-semibold">Issue 1 Unit</button>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Stock Movement Ledger */}
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
        <h3 className="font-bold text-slate-900 mb-3">Recent Stock Movements Ledger</h3>
        {movements.length === 0 ? (
          <p className="text-xs text-slate-500">No stock movements recorded yet.</p>
        ) : (
          <div className="divide-y divide-slate-100 text-xs">
            {movements.map((m) => (
              <div key={m.id} className="py-2.5 flex flex-wrap justify-between gap-2">
                <div>
                  <span className="font-semibold text-slate-900 mr-2">{m.movementType}</span>
                  <span className="text-slate-600">{m.batchNumber} ({formatBloodGroup(m.bloodGroup)} {m.componentType}) — {m.reason}</span>
                </div>
                <div className="text-slate-500">
                  Delta: <strong>{m.unitsChanged > 0 ? `+${m.unitsChanged}` : m.unitsChanged}</strong> • Balance: <strong>{m.balanceAfter}</strong> • {formatDateTime(m.createdAt)}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
