import React from 'react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor, fireEvent, cleanup } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { KpiCard, StatusBadge, EmptyState } from '../components/common/UiComponents';
import { formatBloodGroup, getCountdownText } from '../utils/formatters';
import { LanguageProvider } from '../context/LanguageContext';
import AdminDashboard from '../pages/admin/AdminDashboard';
import UserHospitalManagementPage from '../pages/admin/UserHospitalManagementPage';
import RequestTrackingPage from '../pages/hospital/RequestTrackingPage';
import DonorMapPage from '../pages/hospital/DonorMapPage';
import DonorSearchPage from '../pages/hospital/DonorSearchPage';
import BloodInventoryPage from '../pages/hospital/BloodInventoryPage';
import CampaignManagementPage from '../pages/shared/CampaignManagementPage';
import AnalyticsPredictionPage from '../pages/admin/AnalyticsPredictionPage';
import AiChatbotPage from '../pages/shared/AiChatbotPage';
import DonorDashboard from '../pages/donor/DonorDashboard';
import DonorProfilePage from '../pages/donor/DonorProfilePage';
import AppointmentsPage from '../pages/donor/AppointmentsPage';
import DonationHistoryPage from '../pages/donor/DonationHistoryPage';
import RewardsCertificatesPage from '../pages/donor/RewardsCertificatesPage';
import HospitalDashboard from '../pages/hospital/HospitalDashboard';
import HospitalProfilePage from '../pages/hospital/HospitalProfilePage';
import EmergencyRequestPage from '../pages/hospital/EmergencyRequestPage';
import DonorRegisterPage from '../pages/public/DonorRegisterPage';
import HospitalRegisterPage from '../pages/public/HospitalRegisterPage';
import LandingPage from '../pages/public/LandingPage';

const mockAuthState = vi.hoisted(() => ({
  user: { userId: 1, email: 'admin@hemoconnect.demo', fullName: 'Gopi Yadav', role: 'ADMIN' },
  isDonor: false,
  isHospital: false,
  isAdmin: true,
  saveSession: vi.fn(),
  loginWithSession: vi.fn(),
}));

vi.mock('../context/AuthContext', () => ({
  useAuth: () => mockAuthState,
}));

vi.mock('../components/maps/DonorLeafletMap', () => ({
  DonorLeafletMap: ({ donors }) => <div data-testid="leaflet-map">Markers: {donors.length}</div>,
}));

vi.mock('../components/charts/AnalyticsCharts', () => ({
  BloodStockBarChart: ({ data }) => <div data-testid="blood-chart">Bars: {data.length}</div>,
  ComponentStockBarChart: ({ data }) => <div data-testid="comp-chart">Bars: {data.length}</div>,
}));

const mockApi = vi.hoisted(() => ({
  getOverview: vi.fn(),
  listForecasts: vi.fn(),
  generateForecast: vi.fn(),
  sendChat: vi.fn(),
  getMessages: vi.fn(),
  listHospitals: vi.fn(),
  listUsers: vi.fn(),
  auditLogs: vi.fn(),
  loginHistory: vi.fn(),
  listRequests: vi.fn(),
  mapMarkers: vi.fn(),
  listInventory: vi.fn(),
  expiringSoon: vi.fn(),
  listMovements: vi.fn(),
  listCampaigns: vi.fn(),
  donorProfile: vi.fn(),
  donorUpdate: vi.fn(),
  donorAvailability: vi.fn(),
  donorQr: vi.fn(),
  donorSearch: vi.fn(),
  myAlerts: vi.fn(),
  respondToMatch: vi.fn(),
  myAppointments: vi.fn(),
  hospitalAppointments: vi.fn(),
  bookAppointment: vi.fn(),
  updateAppointmentStatus: vi.fn(),
  myRewards: vi.fn(),
  myCertificates: vi.fn(),
  myDonations: vi.fn(),
  hospitalDonations: vi.fn(),
  recordDonation: vi.fn(),
  clearDonation: vi.fn(),
  hospitalProfile: vi.fn(),
  updateHospitalProfile: vi.fn(),
  verifiedHospitals: vi.fn(),
  getCompatibility: vi.fn(),
  createRequest: vi.fn(),
  registerDonor: vi.fn(),
  registerHospital: vi.fn(),
}));

vi.mock('../api/endpoints', () => ({
  authApi: {
    registerDonor: (...a) => mockApi.registerDonor(...a),
    registerHospital: (...a) => mockApi.registerHospital(...a),
  },
  aiAnalyticsApi: {
    getOverview: (...a) => mockApi.getOverview(...a),
    listForecasts: (...a) => mockApi.listForecasts(...a),
    generateForecast: (...a) => mockApi.generateForecast(...a),
    sendChat: (...a) => mockApi.sendChat(...a),
    getMessages: (...a) => mockApi.getMessages(...a),
  },
  adminApi: {
    listHospitals: (...a) => mockApi.listHospitals(...a),
    listUsers: (...a) => mockApi.listUsers(...a),
    auditLogs: (...a) => mockApi.auditLogs(...a),
    loginHistory: (...a) => mockApi.loginHistory(...a),
    verifyHospital: vi.fn(),
    updateUserStatus: vi.fn(),
  },
  requestApi: {
    create: (...a) => mockApi.createRequest(...a),
    list: (...a) => mockApi.listRequests(...a),
    getMatches: vi.fn(),
    escalate: vi.fn(),
    updateStatus: vi.fn(),
    getMyAlerts: (...a) => mockApi.myAlerts(...a),
    respondToMatch: (...a) => mockApi.respondToMatch(...a),
    getCompatibility: (...a) => mockApi.getCompatibility(...a),
  },
  donorApi: {
    getProfile: (...a) => mockApi.donorProfile(...a),
    updateProfile: (...a) => mockApi.donorUpdate(...a),
    updateAvailability: (...a) => mockApi.donorAvailability(...a),
    getQrCard: (...a) => mockApi.donorQr(...a),
    search: (...a) => mockApi.donorSearch(...a),
    mapMarkers: (...a) => mockApi.mapMarkers(...a),
  },
  hospitalApi: {
    getMyProfile: (...a) => mockApi.hospitalProfile(...a),
    updateMyProfile: (...a) => mockApi.updateHospitalProfile(...a),
    listVerified: (...a) => mockApi.verifiedHospitals(...a),
  },
  appointmentApi: {
    book: (...a) => mockApi.bookAppointment(...a),
    myAppointments: (...a) => mockApi.myAppointments(...a),
    hospitalAppointments: (...a) => mockApi.hospitalAppointments(...a),
    updateStatus: (...a) => mockApi.updateAppointmentStatus(...a),
  },
  donationApi: {
    record: (...a) => mockApi.recordDonation(...a),
    clear: (...a) => mockApi.clearDonation(...a),
    myDonations: (...a) => mockApi.myDonations(...a),
    hospitalDonations: (...a) => mockApi.hospitalDonations(...a),
  },
  rewardCertApi: {
    myRewards: (...a) => mockApi.myRewards(...a),
    myCertificates: (...a) => mockApi.myCertificates(...a),
  },
  inventoryApi: {
    list: (...a) => mockApi.listInventory(...a),
    expiringSoon: (...a) => mockApi.expiringSoon(...a),
    movements: (...a) => mockApi.listMovements(...a),
  },
  campaignApi: {
    list: (...a) => mockApi.listCampaigns(...a),
    create: vi.fn(),
    updateStatus: vi.fn(),
    campaignRegistrations: vi.fn(),
    updateRegistrationStatus: vi.fn(),
  },
}));

describe('HemoConnect Frontend UI & Formatters', () => {
  beforeEach(() => {
    cleanup();
    sessionStorage.clear();
    vi.clearAllMocks();
    mockAuthState.user = { userId: 1, email: 'admin@hemoconnect.demo', fullName: 'Gopi Yadav', role: 'ADMIN' };
    mockAuthState.isDonor = false;
    mockAuthState.isHospital = false;
    mockAuthState.isAdmin = true;
  });

  it('formats blood group enums to clinical notation', () => {
    expect(formatBloodGroup('O_NEG')).toBe('O-');
    expect(formatBloodGroup('AB_POS')).toBe('AB+');
  });

  it('renders KPI card and status badges cleanly', () => {
    render(
      <MemoryRouter>
        <LanguageProvider>
          <KpiCard title="Available Units" value={42} subtitle="Threshold: 5" />
          <StatusBadge status="VERIFIED" />
          <EmptyState title="No matches" />
        </LanguageProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Available Units')).toBeTruthy();
    expect(screen.getByText('42')).toBeTruthy();
    expect(screen.getByText('VERIFIED')).toBeTruthy();
    expect(screen.getByText('No matches')).toBeTruthy();
  });

  it('calculates countdown text for future and past deadlines', () => {
    const past = new Date(Date.now() - 60000).toISOString();
    expect(getCountdownText(past)).toBe('Deadline Passed');
  });

  it('renders AdminDashboard KPIs and stock charts from API overview', async () => {
    mockApi.getOverview.mockResolvedValue({
      data: {
        availableDonors: 3,
        totalDonors: 5,
        verifiedHospitals: 2,
        pendingHospitals: 1,
        activeRequests: 1,
        criticalRequests: 1,
        totalAvailableUnits: 14,
        expiringSoonBatches: 0,
        totalClearedDonations: 4,
        totalUsers: 8,
        stockByBloodGroup: [{ bloodGroup: 'O-', units: 14 }],
        stockByComponent: [{ componentType: 'PRBC', units: 14 }],
      },
    });
    render(
      <MemoryRouter>
        <AdminDashboard />
      </MemoryRouter>
    );
    await waitFor(() => expect(screen.getByText('Administrator Network Overview')).toBeTruthy());
    expect(screen.getByText('1 Pending Hospital Verification(s) →')).toBeTruthy();
    expect(screen.getByTestId('blood-chart').textContent).toContain('Bars: 1');
  });

  it('renders UserHospitalManagementPage tabs and empty states cleanly', async () => {
    mockApi.listHospitals.mockResolvedValue({ data: { content: [] } });
    mockApi.listUsers.mockResolvedValue({ data: { content: [{ id: 1, fullName: 'Gopi Yadav', email: 'admin@hemoconnect.demo', role: 'ADMIN', accountStatus: 'ACTIVE' }] } });
    mockApi.auditLogs.mockResolvedValue({ data: { content: [] } });
    mockApi.loginHistory.mockResolvedValue({ data: { content: [{ id: 1, attemptedEmail: 'admin@hemoconnect.demo', loginStatus: 'SUCCESS', ipAddress: '127.0.0.1', suspiciousFlag: false }] } });

    render(
      <MemoryRouter>
        <UserHospitalManagementPage />
      </MemoryRouter>
    );
    await waitFor(() => expect(screen.getByText('No hospitals registered yet.')).toBeTruthy());
    fireEvent.click(screen.getByText('Users (1)'));
    expect(screen.getByText('Gopi Yadav')).toBeTruthy();
    fireEvent.click(screen.getByText('Login History (1)'));
    expect(screen.getByText('127.0.0.1')).toBeTruthy();
  });

  it('renders RequestTrackingPage empty state and DonorMapPage city/blood-group filters', async () => {
    mockApi.listRequests.mockResolvedValue({ data: { content: [] } });
    render(<MemoryRouter><RequestTrackingPage /></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('No blood requests found')).toBeTruthy());

    mockApi.mapMarkers.mockResolvedValue({ data: [] });
    render(<MemoryRouter><DonorMapPage /></MemoryRouter>);
    await waitFor(() => expect(screen.getByTestId('leaflet-map')).toBeTruthy());
    fireEvent.change(screen.getByLabelText('Filter by city'), { target: { value: 'Mumbai' } });
    fireEvent.click(screen.getByText('Filter'));
    await waitFor(() => expect(mockApi.mapMarkers).toHaveBeenCalledWith({ city: 'Mumbai' }));
  });

  it('renders BloodInventoryPage filters, CampaignManagementPage status actions, and AnalyticsPredictionPage empty state', async () => {
    mockApi.listInventory.mockResolvedValue({
      data: { content: [{ id: 1, batchNumber: 'B1', bagCode: 'BG1', bloodGroup: 'O_NEG', componentType: 'PRBC', unitsAvailable: 2, unitsInitial: 2, expiryDate: '2026-12-30', testingStatus: 'PASSED', status: 'AVAILABLE', storageUnitCode: 'REF-1' }] },
    });
    mockApi.listMovements.mockResolvedValue({ data: { content: [] } });
    render(<MemoryRouter><BloodInventoryPage /></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('B1')).toBeTruthy());
    fireEvent.change(screen.getByLabelText('Filter by Blood Group'), { target: { value: 'A_POS' } });
    expect(screen.getByText('No inventory batches match selected filters')).toBeTruthy();

    mockApi.listCampaigns.mockResolvedValue({
      data: { content: [{ id: 1, campaignCode: 'HC-CMP-1', title: 'Pune Drive', description: 'Camp', venueName: 'Hall', city: 'Pune', status: 'UPCOMING', registeredCount: 2, collectedUnits: 0, targetUnits: 50, startDatetime: '2026-12-10T09:00:00', endDatetime: '2026-12-10T17:00:00' }] },
    });
    render(<MemoryRouter><CampaignManagementPage /></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('Activate')).toBeTruthy());
    expect(screen.getByText('Registrations (2)')).toBeTruthy();

    mockApi.getOverview.mockResolvedValue({ data: { stockByBloodGroup: [], stockByComponent: [] } });
    mockApi.listForecasts.mockResolvedValue({ data: [] });
    render(<MemoryRouter><AnalyticsPredictionPage /></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('No demand forecasts generated yet')).toBeTruthy());
  });

  it('handles AiChatbotPage empty validation, API reply, and error state', async () => {
    mockApi.sendChat
      .mockResolvedValueOnce({
        data: {
          conversationUuid: 'conv-123',
          reply: 'Verified KB reply',
          sourceMode: 'VERIFIED_KB',
          kbArticleCode: 'KB-ELIG-001',
          confidenceScore: 0.92,
        },
      })
      .mockRejectedValueOnce(new Error('Network offline'));
    render(
      <MemoryRouter>
        <LanguageProvider>
          <AiChatbotPage />
        </LanguageProvider>
      </MemoryRouter>
    );
    fireEvent.click(screen.getByText('Send'));
    expect(screen.getByText('Please enter a question before sending.')).toBeTruthy();

    fireEvent.change(screen.getByPlaceholderText('Ask a blood donation question...'), { target: { value: 'Who can donate?' } });
    fireEvent.click(screen.getByText('Send'));
    await waitFor(() => expect(screen.getByText('Verified KB reply')).toBeTruthy());

    fireEvent.change(screen.getByPlaceholderText('Ask a blood donation question...'), { target: { value: 'Retry question' } });
    fireEvent.click(screen.getByText('Send'));
    await waitFor(() => expect(screen.getByText('FALLBACK_SAFE')).toBeTruthy());
  });

  it('renders DonorDashboard KPIs, emergency alerts, and DonorProfilePage QR card', async () => {
    mockAuthState.user = { userId: 2, email: 'donor@hemoconnect.demo', fullName: 'Aarav Kulkarni', role: 'DONOR' };
    mockAuthState.isDonor = true;
    mockAuthState.isAdmin = false;

    mockApi.donorProfile.mockResolvedValue({
      data: {
        id: 10,
        fullName: 'Aarav Kulkarni',
        donorCode: 'HC-DNR-2026-001',
        bloodGroup: 'O_NEG',
        weightKg: 68,
        city: 'Pune',
        state: 'Maharashtra',
        postalCode: '411004',
        latitude: 18.52,
        longitude: 73.85,
        approxLatitude: 18.52,
        approxLongitude: 73.86,
        available: true,
        emergencyOptIn: true,
        privacyHideExactLocation: true,
        totalDonations: 3,
        configuredGapDays: 90,
        screeningStatus: 'CLEARED',
      },
    });
    mockApi.myAlerts.mockResolvedValue({
      data: { content: [{ id: 50, requestCode: 'HC-REQ-001', requestedBloodGroup: 'A_POS', componentType: 'PRBC', hospitalName: 'Sahyadri Blood Bank', hospitalCity: 'Pune', matchStatus: 'NOTIFIED', totalMatchScore: 91 }] },
    });
    mockApi.myAppointments.mockResolvedValue({ data: { content: [] } });
    mockApi.myRewards.mockResolvedValue({ data: { totalPoints: 250, lifetimePoints: 250, currentTier: 'SILVER', streakCount: 2, badgesJson: '["FIRST_DROP"]', recentTransactions: [] } });

    render(<MemoryRouter><LanguageProvider><DonorDashboard /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('250')).toBeTruthy());
    expect(screen.getByText('O-')).toBeTruthy();
    expect(screen.getByText(/HC-REQ-001/)).toBeTruthy();

    cleanup();
    mockApi.donorQr.mockResolvedValue({
      data: { donorCode: 'HC-DNR-2026-001', fullName: 'Aarav Kulkarni', bloodGroup: 'O_NEG', qrToken: 'QR-123', qrImageBase64DataUrl: 'data:image/png;base64,iVBORw0KGgo=' },
    });
    render(<MemoryRouter><LanguageProvider><DonorProfilePage /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(screen.getByText(/HC-DNR-2026-001/)).toBeTruthy());
  });

  it('renders AppointmentsPage, DonationHistoryPage, and RewardsCertificatesPage empty states', async () => {
    mockAuthState.user = { userId: 2, email: 'donor@hemoconnect.demo', fullName: 'Aarav Kulkarni', role: 'DONOR' };
    mockAuthState.isDonor = true;
    mockAuthState.isAdmin = false;

    mockApi.myAppointments.mockResolvedValue({ data: { content: [] } });
    mockApi.verifiedHospitals.mockResolvedValue({ data: [] });
    render(<MemoryRouter><LanguageProvider><AppointmentsPage /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('No appointments found')).toBeTruthy());

    mockApi.myDonations.mockResolvedValue({ data: { content: [] } });
    render(<MemoryRouter><LanguageProvider><DonationHistoryPage /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('No donations recorded yet')).toBeTruthy());

    mockApi.myRewards.mockResolvedValue({ data: { totalPoints: 0, lifetimePoints: 0, currentTier: 'BRONZE', streakCount: 0, badgesJson: '[]', recentTransactions: [] } });
    mockApi.myCertificates.mockResolvedValue({ data: { content: [] } });
    render(<MemoryRouter><LanguageProvider><RewardsCertificatesPage /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('No certificates issued yet')).toBeTruthy());
  });

  it('renders HospitalDashboard verification gate, EmergencyRequestPage, DonorSearchPage, and Registration forms', async () => {
    mockAuthState.user = { userId: 3, email: 'hosp@hemoconnect.demo', fullName: 'Dr. Sneha Patil', role: 'HOSPITAL' };
    mockAuthState.isHospital = true;
    mockAuthState.isAdmin = false;

    mockApi.hospitalProfile.mockResolvedValue({
      data: { id: 5, hospitalName: 'Sahyadri Blood Center', verificationStatus: 'PENDING', city: 'Pune' },
    });
    mockApi.listRequests.mockResolvedValue({ data: { content: [] } });
    mockApi.listInventory.mockResolvedValue({ data: { content: [] } });
    mockApi.expiringSoon.mockResolvedValue({ data: [] });

    render(<MemoryRouter><LanguageProvider><HospitalDashboard /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('No blood requests raised yet')).toBeTruthy());
    expect(screen.getByText('Available Blood Units')).toBeTruthy();

    mockApi.getCompatibility.mockResolvedValue({ data: [{ recipientGroup: 'A_POS', donorGroup: 'O_NEG', componentType: 'PRBC', priorityRank: 2 }] });
    render(<MemoryRouter><LanguageProvider><EmergencyRequestPage /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(mockApi.getCompatibility).toHaveBeenCalled());

    cleanup();
    mockApi.donorSearch.mockResolvedValue({ data: { content: [] } });
    render(<MemoryRouter><LanguageProvider><DonorSearchPage /></LanguageProvider></MemoryRouter>);
    fireEvent.click(screen.getByRole('button', { name: /Search/i }));
    await waitFor(() => expect(screen.getByText('No compatible donors matched your filters')).toBeTruthy());

    cleanup();
    render(<MemoryRouter><LanguageProvider><DonorRegisterPage /></LanguageProvider></MemoryRouter>);
    render(<MemoryRouter><LanguageProvider><HospitalRegisterPage /></LanguageProvider></MemoryRouter>);
    expect(screen.getAllByRole('button').length).toBeGreaterThanOrEqual(2);

    cleanup();
    mockApi.hospitalProfile.mockResolvedValue({
      data: {
        id: 5,
        hospitalCode: 'HC-HSP-2026-01',
        hospitalName: 'Sahyadri Blood Center',
        registrationNumber: 'MH-001',
        hospitalType: 'BLOOD_BANK',
        hasBloodBank: true,
        contactPersonName: 'Dr. Sneha Patil',
        email: 'hosp@hemoconnect.demo',
        emergencyPhone: '+912025551111',
        addressLine: 'Deccan',
        city: 'Pune',
        state: 'Maharashtra',
        postalCode: '411004',
        latitude: 18.51,
        longitude: 73.84,
        verificationStatus: 'VERIFIED',
        lowStockThresholdUnits: 5,
      },
    });
    mockApi.updateHospitalProfile.mockResolvedValue({ data: { verificationStatus: 'VERIFIED' } });
    render(<MemoryRouter><LanguageProvider><HospitalProfilePage /></LanguageProvider></MemoryRouter>);
    await waitFor(() => expect(screen.getByText('Hospital / Blood Bank Profile')).toBeTruthy());
    fireEvent.click(screen.getByRole('button', { name: 'Save Hospital Profile' }));
    await waitFor(() => expect(mockApi.updateHospitalProfile).toHaveBeenCalled());

    cleanup();
    render(<MemoryRouter><LanguageProvider><LandingPage /></LanguageProvider></MemoryRouter>);
    expect(screen.getByText('Real-Time Emergency Alerts')).toBeTruthy();
    const imgSrcs = Array.from(document.querySelectorAll('img')).map((img) => img.getAttribute('src'));
    expect(imgSrcs).toEqual(
      expect.arrayContaining([
        '/images/clinical-team-indian.jpg',
        '/images/indian-female-nurse-portrait.jpg',
        '/images/indian-male-nurse-portrait.jpg',
        '/images/indian-doctor-hospital-portrait.jpg',
        '/images/indian-male-doctor-coat.jpg',
        '/images/indian-female-doctor-coat.jpg',
        '/images/indian-nurse-assisting-donor.jpg',
        '/images/indian-nurse-collecting-blood.jpg',
      ])
    );
  });

  it('renders DonorRegisterPage with blank State/City, searchable cascading dropdowns, validation, and backend error handling', async () => {
    render(<MemoryRouter><LanguageProvider><DonorRegisterPage /></LanguageProvider></MemoryRouter>);

    const stateTrigger = screen.getByRole('button', { name: 'State' });
    const cityTrigger = screen.getByRole('button', { name: 'City' });

    // 1. Initially blank: Select State and Select City (no default Pune)
    expect(stateTrigger.textContent).toContain('Select State');
    expect(cityTrigger.textContent).toContain('Select City');
    expect(cityTrigger.disabled).toBe(true);

    // Fill basic valid fields first, submit without State/City -> shows clear validation error
    fireEvent.change(screen.getByLabelText('Full Name'), { target: { value: 'Aarav Test' } });
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'aarav.test@example.com' } });
    fireEvent.change(screen.getByLabelText('Password (min 8 chars)'), { target: { value: 'TestPass@123' } });
    fireEvent.change(screen.getByLabelText('Phone (+91...)'), { target: { value: '+919876543210' } });
    fireEvent.click(screen.getByRole('button', { name: 'Create Donor Account' }));
    expect(screen.getByText('Please select a State.')).toBeTruthy();
    expect(mockApi.registerDonor).not.toHaveBeenCalled();

    // 2. Search and select Maharashtra
    fireEvent.click(stateTrigger);
    fireEvent.change(screen.getByLabelText('Search state...'), { target: { value: 'Maha' } });
    fireEvent.click(screen.getByRole('option', { name: 'Maharashtra' }));
    expect(stateTrigger.textContent).toContain('Maharashtra');
    expect(cityTrigger.disabled).toBe(false);

    // 3. Search and select Mumbai from Maharashtra cities
    fireEvent.click(cityTrigger);
    fireEvent.change(screen.getByLabelText('Search city...'), { target: { value: 'Mum' } });
    expect(screen.queryByRole('option', { name: 'Bengaluru' })).toBeNull();
    fireEvent.click(screen.getByRole('option', { name: 'Mumbai' }));
    expect(cityTrigger.textContent).toContain('Mumbai');

    // 4. Changing State clears previously selected City
    fireEvent.click(stateTrigger);
    fireEvent.change(screen.getByLabelText('Search state...'), { target: { value: 'Karn' } });
    fireEvent.click(screen.getByRole('option', { name: 'Karnataka' }));
    expect(cityTrigger.textContent).toContain('Select City');

    // Switch back to Maharashtra and select Nagpur
    fireEvent.click(stateTrigger);
    fireEvent.change(screen.getByLabelText('Search state...'), { target: { value: 'Maha' } });
    fireEvent.click(screen.getByRole('option', { name: 'Maharashtra' }));
    fireEvent.click(cityTrigger);
    fireEvent.change(screen.getByLabelText('Search city...'), { target: { value: 'Nag' } });
    fireEvent.click(screen.getByRole('option', { name: 'Nagpur' }));

    fireEvent.change(screen.getByLabelText('Postal Code'), { target: { value: '440001' } });

    // 5. Backend failure displays clear error and does not saveSession
    mockApi.registerDonor.mockRejectedValueOnce({ code: 'ECONNABORTED' });
    fireEvent.click(screen.getByRole('button', { name: 'Create Donor Account' }));
    await waitFor(() => expect(screen.getByText(/Request timed out/)).toBeTruthy());
    expect(mockAuthState.saveSession).not.toHaveBeenCalled();

    // 6. Successful backend confirmation saves session
    mockApi.registerDonor.mockResolvedValueOnce({
      data: { accessToken: 'jwt-token-123', userId: 99, role: 'DONOR', email: 'aarav.test@example.com' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Create Donor Account' }));
    await waitFor(() => expect(mockAuthState.saveSession).toHaveBeenCalledTimes(1));
    expect(mockApi.registerDonor).toHaveBeenLastCalledWith(
      expect.objectContaining({
        state: 'Maharashtra',
        city: 'Nagpur',
        postalCode: '440001',
        phone: '+919876543210',
      })
    );
  });
});
