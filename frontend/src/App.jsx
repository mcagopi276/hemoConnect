import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider } from './context/AuthContext';
import { LanguageProvider } from './context/LanguageContext';
import { WebSocketProvider } from './context/WebSocketContext';
import { DashboardLayout } from './components/layout/DashboardLayout';
import { ProtectedRoute } from './components/layout/ProtectedRoute';
import { RouteSeoManager } from './components/common/RouteSeoManager';

import LandingPage from './pages/public/LandingPage';
import LoginPage from './pages/public/LoginPage';
import DonorRegisterPage from './pages/public/DonorRegisterPage';
import HospitalRegisterPage from './pages/public/HospitalRegisterPage';
import CertificateVerifyPage from './pages/public/CertificateVerifyPage';

import DonorDashboard from './pages/donor/DonorDashboard';
import DonorProfilePage from './pages/donor/DonorProfilePage';
import AppointmentsPage from './pages/donor/AppointmentsPage';
import DonationHistoryPage from './pages/donor/DonationHistoryPage';
import RewardsCertificatesPage from './pages/donor/RewardsCertificatesPage';

import HospitalDashboard from './pages/hospital/HospitalDashboard';
import HospitalProfilePage from './pages/hospital/HospitalProfilePage';
import DonorSearchPage from './pages/hospital/DonorSearchPage';
import DonorMapPage from './pages/hospital/DonorMapPage';
import EmergencyRequestPage from './pages/hospital/EmergencyRequestPage';
import RequestTrackingPage from './pages/hospital/RequestTrackingPage';
import BloodInventoryPage from './pages/hospital/BloodInventoryPage';

import CampaignManagementPage from './pages/shared/CampaignManagementPage';
import AiChatbotPage from './pages/shared/AiChatbotPage';

import AdminDashboard from './pages/admin/AdminDashboard';
import AnalyticsPredictionPage from './pages/admin/AnalyticsPredictionPage';
import UserHospitalManagementPage from './pages/admin/UserHospitalManagementPage';

function withShell(roles, element) {
  return (
    <ProtectedRoute allowedRoles={roles}>
      <DashboardLayout>{element}</DashboardLayout>
    </ProtectedRoute>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <RouteSeoManager />
      <LanguageProvider>
        <AuthProvider>
          <WebSocketProvider>
            <Toaster position="top-right" />
            <Routes>
              {/* Public Routes */}
              <Route path="/" element={<LandingPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register/donor" element={<DonorRegisterPage />} />
              <Route path="/register/hospital" element={<HospitalRegisterPage />} />
              <Route path="/verify-certificate" element={<CertificateVerifyPage />} />

              {/* Donor Routes */}
              <Route path="/donor/dashboard" element={withShell(['DONOR'], <DonorDashboard />)} />
              <Route path="/donor/profile" element={withShell(['DONOR'], <DonorProfilePage />)} />
              <Route path="/donor/map" element={withShell(['DONOR'], <DonorMapPage />)} />
              <Route path="/donor/requests" element={withShell(['DONOR'], <RequestTrackingPage />)} />
              <Route path="/donor/appointments" element={withShell(['DONOR'], <AppointmentsPage />)} />
              <Route path="/donor/donations" element={withShell(['DONOR'], <DonationHistoryPage />)} />
              <Route path="/donor/campaigns" element={withShell(['DONOR'], <CampaignManagementPage />)} />
              <Route path="/donor/rewards" element={withShell(['DONOR'], <RewardsCertificatesPage />)} />

              {/* Hospital Routes */}
              <Route path="/hospital/dashboard" element={withShell(['HOSPITAL'], <HospitalDashboard />)} />
              <Route path="/hospital/profile" element={withShell(['HOSPITAL'], <HospitalProfilePage />)} />
              <Route path="/hospital/emergency-request" element={withShell(['HOSPITAL'], <EmergencyRequestPage />)} />
              <Route path="/hospital/requests" element={withShell(['HOSPITAL'], <RequestTrackingPage />)} />
              <Route path="/hospital/donor-search" element={withShell(['HOSPITAL'], <DonorSearchPage />)} />
              <Route path="/hospital/donor-map" element={withShell(['HOSPITAL'], <DonorMapPage />)} />
              <Route path="/hospital/inventory" element={withShell(['HOSPITAL'], <BloodInventoryPage />)} />
              <Route path="/hospital/appointments" element={withShell(['HOSPITAL'], <AppointmentsPage />)} />
              <Route path="/hospital/donations" element={withShell(['HOSPITAL'], <DonationHistoryPage />)} />
              <Route path="/hospital/campaigns" element={withShell(['HOSPITAL'], <CampaignManagementPage />)} />
              <Route path="/hospital/analytics" element={withShell(['HOSPITAL'], <AnalyticsPredictionPage />)} />

              {/* Admin Routes */}
              <Route path="/admin/dashboard" element={withShell(['ADMIN'], <AdminDashboard />)} />
              <Route path="/admin/management" element={withShell(['ADMIN'], <UserHospitalManagementPage />)} />
              <Route path="/admin/requests" element={withShell(['ADMIN'], <RequestTrackingPage />)} />
              <Route path="/admin/donor-map" element={withShell(['ADMIN'], <DonorMapPage />)} />
              <Route path="/admin/inventory" element={withShell(['ADMIN'], <BloodInventoryPage />)} />
              <Route path="/admin/campaigns" element={withShell(['ADMIN'], <CampaignManagementPage />)} />
              <Route path="/admin/analytics" element={withShell(['ADMIN'], <AnalyticsPredictionPage />)} />

              {/* Shared Authenticated Route */}
              <Route path="/chatbot" element={withShell(['DONOR', 'HOSPITAL', 'ADMIN'], <AiChatbotPage />)} />

              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </WebSocketProvider>
        </AuthProvider>
      </LanguageProvider>
    </BrowserRouter>
  );
}
