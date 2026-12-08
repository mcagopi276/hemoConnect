import api from './axiosClient';

export const authApi = {
  login: (payload) => api.post('/auth/login', payload),
  registerDonor: (payload) => api.post('/auth/register/donor', payload),
  registerHospital: (payload) => api.post('/auth/register/hospital', payload),
  me: () => api.get('/auth/me'),
  updateLanguage: (preferredLanguage) => api.patch('/users/me/language', { preferredLanguage }),
};

export const donorApi = {
  getProfile: () => api.get('/donors/me'),
  updateProfile: (payload) => api.put('/donors/me', payload),
  updateAvailability: (payload) => api.patch('/donors/me/availability', payload),
  getQrCard: () => api.get('/donors/me/qr'),
  search: (params) => api.get('/donors/search', { params }),
  mapMarkers: (params) => api.get('/donors/map', { params }),
};

export const hospitalApi = {
  getMyProfile: () => api.get('/hospitals/me'),
  updateMyProfile: (payload) => api.put('/hospitals/me', payload),
  listVerified: () => api.get('/hospitals/verified'),
};

export const requestApi = {
  create: (payload) => api.post('/requests', payload),
  list: (params) => api.get('/requests', { params }),
  getById: (id) => api.get(`/requests/${id}`),
  getMatches: (id) => api.get(`/requests/${id}/matches`),
  escalate: (id) => api.post(`/requests/${id}/escalate`),
  updateStatus: (id, payload) => api.patch(`/requests/${id}/status`, payload),
  getMyAlerts: (params) => api.get('/matches/me', { params }),
  respondToMatch: (matchId, payload) => api.post(`/matches/${matchId}/respond`, payload),
  getCompatibility: (componentType) => api.get('/compatibility', { params: { componentType } }),
};

export const appointmentApi = {
  book: (payload) => api.post('/appointments', payload),
  myAppointments: (params) => api.get('/appointments/me', { params }),
  hospitalAppointments: (params) => api.get('/appointments/hospital', { params }),
  updateStatus: (id, payload) => api.patch(`/appointments/${id}/status`, payload),
};

export const inventoryApi = {
  addBatch: (payload) => api.post('/inventory', payload),
  list: (params) => api.get('/inventory', { params }),
  expiringSoon: (days = 3) => api.get('/inventory/expiring-soon', { params: { days } }),
  updateQuarantine: (id, payload) => api.patch(`/inventory/${id}/quarantine`, payload),
  issue: (id, payload) => api.post(`/inventory/${id}/issue`, payload),
  movements: (params) => api.get('/inventory/movements', { params }),
};

export const donationApi = {
  record: (payload) => api.post('/donations', payload),
  clear: (id) => api.patch(`/donations/${id}/clear`),
  myDonations: (params) => api.get('/donations/me', { params }),
  hospitalDonations: (params) => api.get('/donations/hospital', { params }),
};

export const campaignApi = {
  list: (params) => api.get('/campaigns', { params }),
  create: (payload) => api.post('/campaigns', payload),
  updateStatus: (id, status) => api.patch(`/campaigns/${id}/status`, { status }),
  register: (id, preferredSlot) => api.post(`/campaigns/${id}/register`, { preferredSlot }),
  myRegistrations: () => api.get('/campaigns/registrations/me'),
  campaignRegistrations: (id) => api.get(`/campaigns/${id}/registrations`),
  updateRegistrationStatus: (id, regId, status) => api.patch(`/campaigns/${id}/registrations/${regId}/status`, { status }),
};

export const rewardCertApi = {
  myRewards: () => api.get('/rewards/me'),
  myCertificates: (params) => api.get('/certificates/me', { params }),
  verifyCertificate: (hash) => api.get(`/certificates/verify/${hash}`),
};

export const notificationApi = {
  list: (params) => api.get('/notifications', { params }),
  unreadCount: () => api.get('/notifications/unread-count'),
  markRead: (id) => api.patch(`/notifications/${id}/read`),
  markAllRead: () => api.patch('/notifications/read-all'),
};

export const aiAnalyticsApi = {
  sendChat: (payload) => api.post('/ai/chatbot/message', payload),
  getMessages: (uuid) => api.get(`/ai/chatbot/conversations/${uuid}/messages`),
  generateForecast: (payload) => api.post('/ai/predictions/forecast', payload),
  listForecasts: (hospitalId) => api.get('/ai/predictions', { params: hospitalId ? { hospitalId } : {} }),
  getOverview: () => api.get('/analytics/overview'),
};

export const adminApi = {
  listUsers: (params) => api.get('/admin/users', { params }),
  updateUserStatus: (id, payload) => api.patch(`/admin/users/${id}/status`, payload),
  listHospitals: (params) => api.get('/admin/hospitals', { params }),
  verifyHospital: (id, payload) => api.patch(`/admin/hospitals/${id}/verify`, payload),
  auditLogs: (params) => api.get('/admin/audit-logs', { params }),
  loginHistory: (params) => api.get('/admin/login-history', { params }),
};
