import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

const axiosClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 120000,
});

axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('hc_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes('/auth/login')) {
      localStorage.removeItem('hc_token');
      localStorage.removeItem('hc_user');
    }
    return Promise.reject(error);
  }
);

export function wakeBackendIfConfigured() {
  if (!import.meta.env.PROD || !import.meta.env.VITE_API_BASE_URL || typeof fetch !== 'function') {
    return;
  }
  const healthUrl = `${import.meta.env.VITE_API_BASE_URL.replace(/\/api\/?$/, '')}/actuator/health`;
  fetch(healthUrl, { method: 'GET', mode: 'cors' }).catch(() => {});
}

export default axiosClient;
