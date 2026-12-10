import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { HeartPulse, Lock, Mail } from 'lucide-react';
import toast from 'react-hot-toast';
import { wakeBackendIfConfigured } from '../../api/axiosClient';
import { authApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { ErrorBanner } from '../../components/common/UiComponents';
import { extractApiError } from '../../utils/formatters';

const SHOW_DEMO_LOGIN = import.meta.env.DEV && import.meta.env.VITE_ENABLE_DEMO_LOGIN !== 'false';
const DEMO_PASSWORD = import.meta.env.VITE_DEMO_PASSWORD || '';

export default function LoginPage() {
  const { saveSession } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    wakeBackendIfConfigured();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const res = await authApi.login({ email, password });
      saveSession(res.data);
      toast.success(`Welcome back, ${res.data.fullName}`);
      const role = res.data.role;
      if (role === 'ADMIN') navigate('/admin/dashboard');
      else if (role === 'HOSPITAL') navigate('/hospital/dashboard');
      else navigate('/donor/dashboard');
    } catch (err) {
      setError(extractApiError(err, 'Invalid credentials'));
    } finally {
      setSubmitting(false);
    }
  };

  const fillDemo = (demoEmail) => {
    if (!SHOW_DEMO_LOGIN) return;
    setEmail(demoEmail);
    setPassword(DEMO_PASSWORD);
  };

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md bg-white rounded-2xl border border-slate-200 shadow-sm p-8">
        <div className="text-center mb-6">
          <Link to="/" className="inline-flex items-center gap-2 text-slate-900 font-bold text-xl">
            <div className="w-9 h-9 rounded-lg bg-red-600 flex items-center justify-center">
              <HeartPulse className="w-5 h-5 text-white" />
            </div>
            HemoConnect
          </Link>
          <p className="text-sm text-slate-500 mt-1">Sign in to your Donor, Hospital, or Admin portal</p>
        </div>

        {error && <div className="mb-4"><ErrorBanner message={error} /></div>}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Email Address</label>
            <div className="relative">
              <Mail className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
              <input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="name@hospital.org"
                className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-red-500"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Password</label>
            <div className="relative">
              <Lock className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-red-500"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full py-2.5 rounded-lg bg-red-600 hover:bg-red-700 disabled:opacity-60 text-white font-semibold text-sm transition"
          >
            {submitting ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        {/* Quick Demo Prefill Buttons (Local development only; stripped from production builds) */}
        {SHOW_DEMO_LOGIN && (
          <div className="mt-6 pt-5 border-t border-slate-200">
            <p className="text-xs font-semibold text-slate-500 mb-2">Local Dev Demo Quick-Fill</p>
            <div className="grid grid-cols-3 gap-2">
              <button
                type="button"
                onClick={() => fillDemo('aarav.donor@hemoconnect.demo')}
                className="text-xs py-1.5 px-2 rounded-lg border border-slate-200 hover:bg-slate-50 font-medium"
              >
                Donor Demo
              </button>
              <button
                type="button"
                onClick={() => fillDemo('hospital.sahyadri@hemoconnect.demo')}
                className="text-xs py-1.5 px-2 rounded-lg border border-slate-200 hover:bg-slate-50 font-medium"
              >
                Hospital Demo
              </button>
              <button
                type="button"
                onClick={() => fillDemo('admin@hemoconnect.demo')}
                className="text-xs py-1.5 px-2 rounded-lg border border-slate-200 hover:bg-slate-50 font-medium"
              >
                Admin Demo
              </button>
            </div>
          </div>
        )}

        <div className="mt-5 text-center text-xs text-slate-600 space-x-3">
          <Link to="/register/donor" className="text-red-600 font-semibold hover:underline">Register as Donor</Link>
          <span>•</span>
          <Link to="/register/hospital" className="text-slate-900 font-semibold hover:underline">Register Hospital</Link>
        </div>
      </div>
    </div>
  );
}
