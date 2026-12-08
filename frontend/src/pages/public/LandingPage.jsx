import React from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  ArrowRight,
  Award,
  Bot,
  Building2,
  CheckCircle2,
  Clock,
  Droplets,
  HeartPulse,
  Lock,
  MapPin,
  QrCode,
  ShieldAlert,
  ShieldCheck,
  Siren,
  Stethoscope,
  UserCheck,
} from 'lucide-react';
import { useLanguage } from '../../context/LanguageContext';

/**
 * Visually verified, royalty-free Unsplash & Pexels healthcare photographs.
 * Landscape slots use 3:2/16:10 photography; portrait slots use 2:3/4:5 photography
 * with object-top framing so faces, heads, and upper bodies are never cropped.
 */
const PHOTOS = {
  hospitalBuildingHero:
    'https://images.unsplash.com/photo-1586773860418-d37222d8fce3?auto=format&fit=crop&w=1600&q=85',
  clinicalTeamRoom:
    'https://images.pexels.com/photos/8460371/pexels-photo-8460371.jpeg?auto=compress&cs=tinysrgb&w=1400',
  nurseBlueScrubsPortrait:
    'https://images.unsplash.com/photo-1594824476967-48c8b964273f?auto=format&fit=crop&w=900&q=85',
  clinicianBlueScrubsPortrait:
    'https://images.unsplash.com/photo-1622253692010-333f2da6031d?auto=format&fit=crop&w=900&q=85',
  hospitalDoctorPortrait:
    'https://images.unsplash.com/photo-1582750433449-648ed127bb54?auto=format&fit=crop&w=900&q=85',
  maleDoctorWhiteCoat:
    'https://images.unsplash.com/photo-1612349317150-e413f6a5b16d?auto=format&fit=crop&w=1200&q=85',
  femaleDoctorWhiteCoat:
    'https://images.unsplash.com/photo-1559839734-2b71ea197ec2?auto=format&fit=crop&w=1200&q=85',
  donationChairNurse:
    'https://images.unsplash.com/photo-1615461066841-6116e61058f4?auto=format&fit=crop&w=1400&q=85',
  nurseCollectingBlood:
    'https://images.pexels.com/photos/6285344/pexels-photo-6285344.jpeg?auto=compress&cs=tinysrgb&w=1200',
  donorOnMedicalBed:
    'https://images.pexels.com/photos/12820057/pexels-photo-12820057.jpeg?auto=compress&cs=tinysrgb&w=1200',
  bloodBankReception:
    'https://images.unsplash.com/photo-1519494026892-80bbd2d6fd0d?auto=format&fit=crop&w=1400&q=85',
  bloodBankLaboratory:
    'https://images.unsplash.com/photo-1579154204601-01588f351e67?auto=format&fit=crop&w=1400&q=85',
  emergencyEntrance:
    'https://images.pexels.com/photos/263402/pexels-photo-263402.jpeg?auto=compress&cs=tinysrgb&w=1200',
};

export default function LandingPage() {
  const { lang, changeLanguage, t } = useLanguage();

  const features = [
    {
      icon: Siren,
      title: 'Real-Time Emergency Alerts',
      desc: 'WebSocket/STOMP and email dispatch with configurable 5–50 km radius escalation.',
      tag: 'Emergency SLA',
    },
    {
      icon: Droplets,
      title: 'Component-Specific Compatibility',
      desc: 'Clinically separated rules for PRBC, Whole Blood, Plasma, Platelets & Cryoprecipitate.',
      tag: 'Clinical Matrix',
    },
    {
      icon: MapPin,
      title: 'Privacy-Safe Donor Map',
      desc: 'Leaflet OpenStreetMap visualization with coarsened donor pins and consent-gated contacts.',
      tag: 'Privacy First',
    },
    {
      icon: Activity,
      title: 'Batch, Quarantine & Expiry',
      desc: 'Full blood-bag lifecycle from TTI quarantine to safe release, issue, and low-stock alerts.',
      tag: 'FEFO Inventory',
    },
    {
      icon: Award,
      title: 'QR Donor ID & Certificates',
      desc: 'SHA-256 verifiable digital donation certificates, donor points, tiers, and badges.',
      tag: 'Verified Record',
    },
    {
      icon: Bot,
      title: 'Multilingual AI Assistant',
      desc: 'Grounded FAQ guidance in English, Hindi, and Marathi plus baseline demand forecasting.',
      tag: 'Verified KB',
    },
  ];

  const compatibilityRules = [
    {
      component: 'PRBC (Red Blood Cells)',
      universalDonor: 'O-',
      universalRecipient: 'AB+',
      ruleNote: 'Antigen-safe red cell compatibility; O- prioritized for unmatched trauma emergencies.',
    },
    {
      component: 'Fresh Frozen Plasma (FFP)',
      universalDonor: 'AB (AB+ / AB-)',
      universalRecipient: 'O (O+ / O-)',
      ruleNote: 'Inverse plasma antibody matching: AB plasma carries no anti-A or anti-B antibodies.',
    },
    {
      component: 'Platelets (RDP / SDP)',
      universalDonor: 'ABO-Identical Preferred',
      universalRecipient: 'Cross-Checked Plasma Rules',
      ruleNote: 'Prioritizes identical ABO groups and short 5-day expiry FEFO tracking.',
    },
    {
      component: 'Whole Blood & Cryoprecipitate',
      universalDonor: 'Validated Matrix Rules',
      universalRecipient: 'Component-Enforced',
      ruleNote: 'Backend compatibility tables enforce exact donor-to-recipient screening per component.',
    },
  ];

  const donorProcessSteps = [
    {
      step: '01',
      title: 'Register & Receive QR Donor ID',
      desc: 'Complete your donor profile with blood group, weight, and privacy-masked coordinates.',
    },
    {
      step: '02',
      title: 'Book a Slot or Accept an Emergency Match',
      desc: 'Choose duplicate-safe appointment slots at verified blood banks or respond to nearby alerts.',
    },
    {
      step: '03',
      title: 'Clinical Screening & SHA-256 Certificate',
      desc: 'After hemoglobin review and TTI quarantine clearance, earn reward points and a QR certificate.',
    },
  ];

  const trustGuarantees = [
    {
      icon: ShieldCheck,
      title: 'Administrator-Verified Hospitals',
      desc: 'Medical facilities require administrator license verification before raising blood requests or managing stock.',
    },
    {
      icon: Lock,
      title: 'Coarse Location Privacy (~1.1 km)',
      desc: 'Public maps round coordinates to protect donor home addresses; phone numbers stay hidden until donor acceptance.',
    },
    {
      icon: QrCode,
      title: 'Tamper-Evident Certificates & Audit Trail',
      desc: 'Every cleared donation issues a SHA-256 verifiable certificate alongside immutable stock and security audit logs.',
    },
    {
      icon: UserCheck,
      title: '90-Day Prototype Eligibility Filter',
      desc: 'Automated gap scheduling protects donors while final clinical eligibility always remains with medical personnel.',
    },
  ];

  return (
    <div className="min-h-screen bg-white text-slate-900 flex flex-col">
      {/* Clinical Top Utility Strip */}
      <div className="bg-[#081226] text-slate-300 text-[11px] border-b border-slate-800/80 hidden sm:block">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 h-9 flex items-center justify-between">
          <div className="flex items-center gap-4">
            <span className="inline-flex items-center gap-2 font-semibold text-slate-100">
              <span className="w-2 h-2 rounded-full bg-red-500 hc-pulse-dot" />
              HemoConnect Clinical Blood Network
            </span>
            <span className="text-slate-600">|</span>
            <span>TTI Quarantine &amp; FEFO Inventory Management</span>
          </div>
          <span className="text-slate-300">PRBC • Whole Blood • Plasma • Platelets • Cryoprecipitate</span>
        </div>
      </div>

      {/* Sticky White Header */}
      <header className="border-b border-slate-200/90 sticky top-0 bg-white/95 backdrop-blur-md z-30 shadow-sm">
        <div className="max-w-7xl mx-auto px-3 sm:px-6 h-16 flex items-center justify-between gap-2 sm:gap-4">
          <Link to="/" className="flex items-center gap-2 sm:gap-2.5 min-w-0">
            <div className="w-9 h-9 sm:w-10 sm:h-10 rounded-xl bg-gradient-to-br from-red-600 to-red-700 flex items-center justify-center shadow-md shadow-red-600/20 shrink-0">
              <HeartPulse className="w-5 h-5 text-white" />
            </div>
            <div className="min-w-0">
              <span className="font-bold text-base sm:text-lg tracking-tight text-[#0B162C] block leading-none truncate">
                HemoConnect
              </span>
              <span className="text-[9px] sm:text-[10px] font-semibold uppercase tracking-wider sm:tracking-widest text-red-600 block truncate">
                International Blood Care
              </span>
            </div>
          </Link>

          <nav aria-label="Primary Navigation" className="hidden lg:flex items-center gap-6 text-sm font-medium text-slate-600">
            <a href="#medical-team" className="hover:text-[#0B162C] transition">Doctors &amp; Nurses</a>
            <a href="#donation-process" className="hover:text-[#0B162C] transition">Blood Donation</a>
            <a href="#hospital-blood-bank" className="hover:text-[#0B162C] transition">Blood Bank</a>
            <a href="#compatibility" className="hover:text-[#0B162C] transition">Compatibility</a>
            <a href="#features" className="hover:text-[#0B162C] transition">Emergency Response</a>
            <Link to="/verify-certificate" className="text-red-700 hover:text-red-800 font-semibold transition">
              Verify Certificate
            </Link>
          </nav>

          <div className="flex items-center gap-1.5 sm:gap-3 shrink-0">
            <select
              aria-label="Language"
              value={lang}
              onChange={(e) => changeLanguage(e.target.value)}
              className="text-xs font-semibold border border-slate-300 rounded-lg px-2 sm:px-2.5 py-1.5 bg-white text-slate-700 focus:outline-none focus:ring-2 focus:ring-red-500"
            >
              <option value="en">English</option>
              <option value="hi">हिन्दी</option>
              <option value="mr">मराठी</option>
            </select>
            <Link
              to="/verify-certificate"
              className="hidden sm:inline-flex lg:hidden text-xs font-semibold text-slate-700 hover:text-red-600 px-2 py-1.5"
            >
              Verify
            </Link>
            <Link
              to="/login"
              className="px-3 sm:px-4 py-2 rounded-lg bg-[#0B162C] hover:bg-slate-800 text-white text-xs sm:text-sm font-semibold shadow-sm transition whitespace-nowrap"
            >
              {t('login')}
            </Link>
          </div>
        </div>
      </header>

      {/* 1. Premium Hero Section with Large Modern Hospital Photograph */}
      <section className="relative bg-[#0B162C] text-white overflow-hidden">
        <img
          src={PHOTOS.hospitalBuildingHero}
          alt="Modern hospital facility building connected to HemoConnect"
          className="absolute inset-0 w-full h-full object-cover object-center opacity-40"
        />
        <div className="absolute inset-0 bg-gradient-to-r from-[#081226] via-[#0B162C]/90 to-[#0B162C]/55" />
        <div className="absolute inset-0 bg-gradient-to-t from-[#081226] via-transparent to-transparent" />

        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 py-14 sm:py-20 lg:py-24">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-10 lg:gap-12 items-center">
            <div className="lg:col-span-6 space-y-6 hc-animate-fade-up">
              <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-red-600/20 border border-red-400/35 text-red-100 text-xs font-semibold backdrop-blur-sm">
                <ShieldCheck className="w-4 h-4 text-red-400 shrink-0" />
                <span>{t('tagline')}</span>
              </div>

              <h1 className="text-4xl sm:text-5xl lg:text-[3.4rem] font-extrabold tracking-tight leading-[1.1] text-white">
                Every Drop Counts.{' '}
                <span className="text-red-400">Every Life Matters.</span>
              </h1>

              <p className="text-base sm:text-lg text-slate-200 max-w-xl leading-relaxed">
                A trusted healthcare coordination platform connecting voluntary blood donors, skilled
                nursing teams, verified hospitals, and licensed blood banks with component-specific
                matching and quarantine-safe inventory tracking.
              </p>

              <div className="pt-2 flex flex-wrap items-center gap-3.5">
                <Link
                  to="/register/donor"
                  className="px-6 py-3.5 rounded-xl bg-red-600 hover:bg-red-700 text-white font-semibold text-sm shadow-lg shadow-red-600/30 inline-flex items-center gap-2 transition"
                >
                  {t('registerDonor')}
                  <ArrowRight className="w-4 h-4" />
                </Link>
                <Link
                  to="/register/hospital"
                  className="px-6 py-3.5 rounded-xl bg-white text-[#0B162C] hover:bg-slate-100 font-semibold text-sm shadow-lg inline-flex items-center gap-2 transition"
                >
                  <Building2 className="w-4 h-4 text-red-600" />
                  {t('registerHospital')}
                </Link>
                <Link
                  to="/login"
                  className="px-5 py-3.5 rounded-xl border border-slate-400/50 bg-white/5 hover:bg-white/10 text-white font-semibold text-sm backdrop-blur-sm transition"
                >
                  {t('login')}
                </Link>
              </div>

              <div className="pt-2 flex flex-wrap gap-x-6 gap-y-2 text-xs text-slate-300">
                <span className="inline-flex items-center gap-1.5">
                  <CheckCircle2 className="w-4 h-4 text-emerald-400" />
                  Verified Hospitals Only
                </span>
                <span className="inline-flex items-center gap-1.5">
                  <CheckCircle2 className="w-4 h-4 text-emerald-400" />
                  5–50 km Emergency Escalation
                </span>
                <span className="inline-flex items-center gap-1.5">
                  <CheckCircle2 className="w-4 h-4 text-emerald-400" />
                  Privacy-Masked Donor Locations
                </span>
              </div>
            </div>

            {/* Framed Clinical Care Team & Hospital Card (Natural 3:2 Landscape Aspect Ratio) */}
            <div className="lg:col-span-6 hc-animate-fade-up hc-animate-delay-1">
              <div className="rounded-2xl overflow-hidden border border-white/15 bg-[#081226] shadow-2xl">
                <div className="hc-photo-frame aspect-[3/2] overflow-hidden bg-slate-800">
                  <img
                    src={PHOTOS.clinicalTeamRoom}
                    alt="Doctors wearing white coats with stethoscopes and smiling nurses in medical uniforms inside a hospital room"
                    className="w-full h-full object-cover object-top"
                  />
                </div>
                <div className="p-5 sm:p-6 bg-gradient-to-r from-[#081226] via-[#0F1E3A] to-[#081226] border-t border-white/10 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <div>
                    <p className="text-xs font-bold uppercase tracking-wider text-red-400">
                      Hospital &amp; Nursing Coordination
                    </p>
                    <p className="text-sm font-medium text-slate-100 mt-1">
                      Doctors, phlebotomy nurses, and blood bank officers collaborating in real time.
                    </p>
                  </div>
                  <span className="text-[11px] px-3 py-1 rounded-full bg-emerald-500/15 text-emerald-300 border border-emerald-500/30 font-semibold shrink-0 self-start sm:self-center">
                    Verified Care Team
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* 2. Healthcare Professionals Section (Naturally Smiling Nurses & White-Coat Doctors) */}
      <section id="medical-team" className="bg-white py-16 sm:py-20 border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 space-y-12">
          <div className="max-w-3xl">
            <span className="text-xs font-bold uppercase tracking-widest text-red-600">
              Clinical Care &amp; Nursing Excellence
            </span>
            <h2 className="text-2xl sm:text-4xl font-extrabold text-[#0B162C] mt-2">
              Compassionate Nurses &amp; Physicians Guiding Every Donation
            </h2>
            <p className="text-sm sm:text-base text-slate-600 mt-3 leading-relaxed">
              Every blood collection, pre-donation screening check, and component transfusion is
              overseen by trained nurses and medical officers inside verified healthcare institutions.
            </p>
          </div>

          {/* Portrait Spotlight Grid (Uses 4:5 Portrait Aspect Ratio + object-top so Faces, Heads & Arms Are Never Cropped) */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <article className="bg-slate-50 rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover flex flex-col">
              <div className="hc-photo-frame aspect-[4/5] overflow-hidden bg-slate-200">
                <img
                  src={PHOTOS.nurseBlueScrubsPortrait}
                  alt="Smiling female nurse wearing a clean blue medical uniform with neat hair and confident posture"
                  className="w-full h-full object-cover object-top"
                />
              </div>
              <div className="p-5 flex-1">
                <span className="text-[11px] font-bold uppercase tracking-wider text-red-600">
                  Donor Care Nursing
                </span>
                <h3 className="text-base font-bold text-[#0B162C] mt-1">
                  Welcoming Phlebotomy Support
                </h3>
                <p className="text-xs sm:text-sm text-slate-600 mt-1.5 leading-relaxed">
                  Trained nursing staff greet voluntary donors, confirm appointment slots, and monitor post-donation comfort.
                </p>
              </div>
            </article>

            <article className="bg-slate-50 rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover flex flex-col">
              <div className="hc-photo-frame aspect-[4/5] overflow-hidden bg-slate-200">
                <img
                  src={PHOTOS.clinicianBlueScrubsPortrait}
                  alt="Friendly clinician in blue medical uniform wearing a stethoscope with a natural smile"
                  className="w-full h-full object-cover object-top"
                />
              </div>
              <div className="p-5 flex-1">
                <span className="text-[11px] font-bold uppercase tracking-wider text-red-600">
                  Pre-Donation Screening
                </span>
                <h3 className="text-base font-bold text-[#0B162C] mt-1">
                  Clinical Eligibility Assessment
                </h3>
                <p className="text-xs sm:text-sm text-slate-600 mt-1.5 leading-relaxed">
                  Medical personnel review hemoglobin readings, vitals, and recovery intervals before clearance.
                </p>
              </div>
            </article>

            <article className="bg-slate-50 rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover flex flex-col">
              <div className="hc-photo-frame aspect-[4/5] overflow-hidden bg-slate-200">
                <img
                  src={PHOTOS.hospitalDoctorPortrait}
                  alt="Doctor in crisp white coat and stethoscope outside a hospital medical facility"
                  className="w-full h-full object-cover object-top"
                />
              </div>
              <div className="p-5 flex-1">
                <span className="text-[11px] font-bold uppercase tracking-wider text-[#0B162C]">
                  Medical Supervision
                </span>
                <h3 className="text-base font-bold text-[#0B162C] mt-1">
                  Transfusion Officer Sign-Off
                </h3>
                <p className="text-xs sm:text-sm text-slate-600 mt-1.5 leading-relaxed">
                  Hospital doctors sign off emergency blood requests and oversee serology-cleared unit issuance.
                </p>
              </div>
            </article>
          </div>

          {/* Physicians Row (Uses Natural 3:2 Landscape Aspect Ratio + object-top) */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover grid grid-cols-1 sm:grid-cols-12">
              <div className="sm:col-span-6 hc-photo-frame aspect-[3/2] sm:aspect-auto sm:min-h-[240px] overflow-hidden bg-slate-100">
                <img
                  src={PHOTOS.maleDoctorWhiteCoat}
                  alt="Male physician in white medical coat with stethoscope"
                  className="w-full h-full object-cover object-top"
                />
              </div>
              <div className="sm:col-span-6 p-6 flex flex-col justify-center space-y-2">
                <span className="text-[11px] font-bold uppercase tracking-wider text-red-600">
                  Emergency Care Physicians
                </span>
                <h3 className="text-lg font-bold text-[#0B162C]">
                  Rapid Component Allocation
                </h3>
                <p className="text-xs sm:text-sm text-slate-600 leading-relaxed">
                  Surgeons and emergency physicians raise CRITICAL (2h), URGENT (6h), or NORMAL (24h)
                  component requests directly from the hospital portal.
                </p>
              </div>
            </div>

            <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover grid grid-cols-1 sm:grid-cols-12">
              <div className="sm:col-span-6 hc-photo-frame aspect-[3/2] sm:aspect-auto sm:min-h-[240px] overflow-hidden bg-slate-100">
                <img
                  src={PHOTOS.femaleDoctorWhiteCoat}
                  alt="Smiling female doctor wearing a crisp white medical coat"
                  className="w-full h-full object-cover object-top"
                />
              </div>
              <div className="sm:col-span-6 p-6 flex flex-col justify-center space-y-2">
                <span className="text-[11px] font-bold uppercase tracking-wider text-[#0B162C]">
                  Hematology &amp; Quality Review
                </span>
                <h3 className="text-lg font-bold text-[#0B162C]">
                  Safe Quarantine Release Protocol
                </h3>
                <p className="text-xs sm:text-sm text-slate-600 leading-relaxed">
                  Authorized medical officers verify TTI/NAT test results before releasing blood batches
                  from quarantine into hospital inventory.
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* 3. Blood Donation Process Section with Realistic Bed & Collection Photos */}
      <section id="donation-process" className="bg-slate-50 hc-medical-grid py-16 sm:py-20 border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 space-y-12">
          <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
            <div className="max-w-2xl">
              <span className="text-xs font-bold uppercase tracking-widest text-red-600">
                Blood Donation Workflow
              </span>
              <h2 className="text-2xl sm:text-4xl font-extrabold text-[#0B162C] mt-2">
                Safe, Comfortable Blood Collection From Check-In to Certificate
              </h2>
            </div>
            <Link
              to="/register/donor"
              className="inline-flex items-center gap-2 text-sm font-bold text-red-600 hover:text-red-700 shrink-0"
            >
              Become a Voluntary Donor <ArrowRight className="w-4 h-4" />
            </Link>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
            {/* Large Landscape Photo: Person Donating While Nurse Assists */}
            <div className="lg:col-span-5 bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover flex flex-col">
              <div className="hc-photo-frame aspect-[3/2] overflow-hidden bg-slate-200">
                <img
                  src={PHOTOS.donationChairNurse}
                  alt="Medical nurse carefully assisting a blood donor seated in a clinical donation chair"
                  className="w-full h-full object-cover object-center"
                />
              </div>
              <div className="p-6 flex-1 flex flex-col justify-between space-y-3">
                <div>
                  <span className="inline-block text-[11px] font-bold uppercase tracking-wider text-red-600 bg-red-50 px-2.5 py-1 rounded-md">
                    Assisted Blood Collection
                  </span>
                  <h3 className="text-lg font-bold text-[#0B162C] mt-3">
                    Nurse-Supervised Donation Care
                  </h3>
                  <p className="text-sm text-slate-600 mt-1.5 leading-relaxed">
                    Nurses prepare sterile collection kits, verify donor QR identity, and monitor every step
                    of the donation session.
                  </p>
                </div>
                <div className="pt-2 flex flex-wrap gap-4 text-xs font-semibold text-slate-700">
                  <span className="inline-flex items-center gap-1.5">
                    <Clock className="w-4 h-4 text-red-600" /> Duplicate-Safe Time Slots
                  </span>
                  <span className="inline-flex items-center gap-1.5">
                    <QrCode className="w-4 h-4 text-red-600" /> QR Donor ID Check-In
                  </span>
                </div>
              </div>
            </div>

            {/* Middle Landscape Photo: Nurse Wearing Gloves Collecting Blood */}
            <div className="lg:col-span-4 bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover flex flex-col">
              <div className="hc-photo-frame aspect-[3/2] overflow-hidden bg-slate-200">
                <img
                  src={PHOTOS.nurseCollectingBlood}
                  alt="Nurse wearing sterile blue medical gloves carefully collecting blood from a donor arm"
                  className="w-full h-full object-cover object-center"
                />
              </div>
              <div className="p-6 flex-1 space-y-2">
                <span className="inline-block text-[11px] font-bold uppercase tracking-wider text-[#0B162C] bg-slate-100 px-2.5 py-1 rounded-md">
                  Sterile Venipuncture
                </span>
                <h3 className="text-lg font-bold text-[#0B162C] mt-2">
                  Clinical Volume &amp; Unit Logging
                </h3>
                <p className="text-sm text-slate-600 leading-relaxed">
                  Unit volume, component type, and hemoglobin levels are recorded accurately with automatic
                  quarantine batch creation.
                </p>
              </div>
            </div>

            {/* Right Square Photo: Donor Comfortably Donating on Medical Bed (Natural 1:1 Aspect Ratio) */}
            <div className="lg:col-span-3 bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm hc-card-hover flex flex-col">
              <div className="hc-photo-frame aspect-square overflow-hidden bg-slate-200">
                <img
                  src={PHOTOS.donorOnMedicalBed}
                  alt="Person comfortably donating blood on a hospital medical bed while holding a stress ball"
                  className="w-full h-full object-cover object-center"
                />
              </div>
              <div className="p-5 flex-1 space-y-1.5">
                <span className="text-[11px] font-bold uppercase tracking-wider text-red-600">
                  Medical Bed Donation
                </span>
                <h3 className="text-base font-bold text-[#0B162C]">
                  Post-Donation Care
                </h3>
                <p className="text-xs sm:text-sm text-slate-600 leading-relaxed">
                  Comfortable medical beds, 90-day recovery gap tracking, and digital reward badges.
                </p>
              </div>
            </div>
          </div>

          {/* 3-Step Timeline */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {donorProcessSteps.map((item) => (
              <div
                key={item.step}
                className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm hc-card-hover"
              >
                <span className="inline-block text-xs font-extrabold tracking-widest text-red-600 bg-red-50 px-3 py-1 rounded-md">
                  STEP {item.step}
                </span>
                <h3 className="font-bold text-[#0B162C] mt-3">{item.title}</h3>
                <p className="text-sm text-slate-600 mt-1.5 leading-relaxed">{item.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* 4. Hospital & Modern Blood Bank Section (Dark Navy Theme + Verified Lab/Hospital Photos) */}
      <section id="hospital-blood-bank" className="bg-[#0B162C] text-white py-16 sm:py-20">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
          <div className="lg:col-span-6 grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="hc-photo-frame rounded-2xl overflow-hidden border border-white/15 aspect-[3/2] bg-slate-800 shadow-lg">
              <img
                src={PHOTOS.bloodBankReception}
                alt="Modern hospital facility featuring blood bank department reception"
                className="w-full h-full object-cover object-center"
              />
            </div>
            <div className="hc-photo-frame rounded-2xl overflow-hidden border border-white/15 aspect-[3/2] bg-slate-800 shadow-lg">
              <img
                src={PHOTOS.emergencyEntrance}
                alt="Modern hospital emergency room entrance"
                className="w-full h-full object-cover object-center"
              />
            </div>
            <div className="sm:col-span-2 hc-photo-frame rounded-2xl overflow-hidden border border-white/15 aspect-[16/9] bg-slate-800 shadow-lg">
              <img
                src={PHOTOS.bloodBankLaboratory}
                alt="Blood bank specialist operating modern laboratory screening equipment"
                className="w-full h-full object-cover object-center"
              />
            </div>
          </div>

          <div className="lg:col-span-6 space-y-6">
            <span className="text-xs font-bold uppercase tracking-widest text-red-400">
              For Hospitals &amp; Licensed Blood Banks
            </span>
            <h2 className="text-2xl sm:text-4xl font-extrabold leading-tight">
              Quarantine-Safe Blood Bank Inventory &amp; Emergency Dispatch
            </h2>
            <p className="text-sm sm:text-base text-slate-300 leading-relaxed">
              Verified hospitals manage component inventory from TTI quarantine to FEFO clinical issue,
              host blood donation drives, and forecast demand across 7, 14, and 30-day horizons.
            </p>

            <div className="space-y-3.5 text-sm">
              <div className="flex items-start gap-3">
                <CheckCircle2 className="w-5 h-5 text-red-400 shrink-0 mt-0.5" />
                <div>
                  <strong className="text-white">Priority SLA &amp; Radius Escalation:</strong>{' '}
                  <span className="text-slate-300">
                    CRITICAL (2h), URGENT (6h), and NORMAL (24h) requests escalate across 5 → 10 → 25 → 50 km.
                  </span>
                </div>
              </div>
              <div className="flex items-start gap-3">
                <CheckCircle2 className="w-5 h-5 text-red-400 shrink-0 mt-0.5" />
                <div>
                  <strong className="text-white">Batch Quarantine &amp; Movement Ledger:</strong>{' '}
                  <span className="text-slate-300">
                    Track inbound units, TTI release, reactive holds, expiring-soon alerts (3 days), and clinical issues.
                  </span>
                </div>
              </div>
              <div className="flex items-start gap-3">
                <CheckCircle2 className="w-5 h-5 text-red-400 shrink-0 mt-0.5" />
                <div>
                  <strong className="text-white">Donation Campaign Management:</strong>{' '}
                  <span className="text-slate-300">
                    Launch drives, verify donor check-ins, and issue digital certificates automatically upon clearance.
                  </span>
                </div>
              </div>
            </div>

            <div className="pt-2 flex flex-wrap gap-3">
              <Link
                to="/register/hospital"
                className="px-6 py-3 rounded-xl bg-red-600 hover:bg-red-700 text-white font-semibold text-sm inline-flex items-center gap-2 shadow-lg shadow-red-600/25 transition"
              >
                <Building2 className="w-4 h-4" />
                {t('registerHospital')}
              </Link>
              <Link
                to="/login"
                className="px-6 py-3 rounded-xl border border-slate-500 hover:bg-white/10 text-white font-semibold text-sm inline-flex items-center gap-2 transition"
              >
                {t('login')}
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* 5. Component-Specific Blood Compatibility Section */}
      <section id="compatibility" className="bg-slate-50 py-16 sm:py-20 border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 space-y-10">
          <div className="text-center max-w-2xl mx-auto">
            <span className="text-xs font-bold uppercase tracking-widest text-red-600">
              Clinical Compatibility Standards
            </span>
            <h2 className="text-2xl sm:text-3xl font-extrabold text-[#0B162C] mt-2">
              Component-Specific Blood Compatibility Matrix
            </h2>
            <p className="text-sm sm:text-base text-slate-600 mt-3">
              Red cells, plasma, and platelets follow distinct immunological rules—HemoConnect enforces
              dedicated compatibility logic for every blood component.
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
            {compatibilityRules.map((rule) => (
              <div
                key={rule.component}
                className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm hc-card-hover flex flex-col justify-between space-y-4"
              >
                <div>
                  <div className="w-10 h-10 rounded-xl bg-red-50 border border-red-100 text-red-600 flex items-center justify-center mb-4">
                    <Droplets className="w-5 h-5" />
                  </div>
                  <h3 className="font-bold text-[#0B162C] text-base">{rule.component}</h3>
                  <p className="text-xs sm:text-sm text-slate-600 mt-2 leading-relaxed">{rule.ruleNote}</p>
                </div>
                <div className="pt-3 border-t border-slate-100 text-xs space-y-1">
                  <div className="flex justify-between gap-2">
                    <span className="text-slate-500">Universal / Primary:</span>
                    <span className="font-bold text-red-600">{rule.universalDonor}</span>
                  </div>
                  <div className="flex justify-between gap-2">
                    <span className="text-slate-500">Recipient Rule:</span>
                    <span className="font-semibold text-[#0B162C]">{rule.universalRecipient}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* 6. Emergency Blood Response & Platform Features (Preserving All 6 Core Feature Titles) */}
      <section id="features" className="bg-white py-16 sm:py-20 border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 space-y-12">
          <div className="text-center max-w-2xl mx-auto">
            <span className="text-xs font-bold uppercase tracking-widest text-red-600">
              Emergency Blood Response Platform
            </span>
            <h2 className="text-2xl sm:text-3xl font-extrabold text-[#0B162C] mt-2">
              Integrated Capabilities Across Donor, Hospital &amp; Admin Portals
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {features.map((f) => {
              const Icon = f.icon;
              return (
                <div
                  key={f.title}
                  className="rounded-2xl border border-slate-200 p-6 bg-white shadow-sm hc-card-hover flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-center justify-between mb-4">
                      <div className="w-11 h-11 rounded-xl bg-red-50 border border-red-100 text-red-600 flex items-center justify-center">
                        <Icon className="w-5 h-5" />
                      </div>
                      <span className="text-[11px] font-bold uppercase tracking-wider text-[#0B162C] bg-slate-100 px-2.5 py-1 rounded-full">
                        {f.tag}
                      </span>
                    </div>
                    <h3 className="text-base font-bold text-[#0B162C]">{f.title}</h3>
                    <p className="mt-2 text-sm text-slate-600 leading-relaxed">{f.desc}</p>
                  </div>
                  <div className="mt-5 pt-4 border-t border-slate-100 flex items-center justify-between text-xs font-semibold text-red-600">
                    <span>Available across network portals</span>
                    <ArrowRight className="w-3.5 h-3.5" />
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* 7. Trust, Privacy & Clinical Safety Information */}
      <section className="bg-slate-50 py-14 sm:py-16">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 space-y-8">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
            {trustGuarantees.map((g) => {
              const Icon = g.icon;
              return (
                <div key={g.title} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
                  <div className="w-10 h-10 rounded-lg bg-[#0B162C] text-white flex items-center justify-center mb-3">
                    <Icon className="w-5 h-5 text-red-400" />
                  </div>
                  <h3 className="text-sm font-bold text-[#0B162C]">{g.title}</h3>
                  <p className="text-xs text-slate-600 mt-1.5 leading-relaxed">{g.desc}</p>
                </div>
              );
            })}
          </div>

          <div className="bg-amber-50 border border-amber-200 rounded-2xl p-5 text-xs sm:text-sm text-amber-900 flex items-start sm:items-center gap-3 shadow-sm">
            <ShieldAlert className="w-5 h-5 text-amber-600 shrink-0 mt-0.5 sm:mt-0" />
            <span>{t('medicalDisclaimer')}</span>
          </div>
        </div>
      </section>

      {/* 8. Professional Healthcare Footer */}
      <footer className="bg-[#081226] text-slate-300 border-t border-slate-800 mt-auto">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 py-12 grid grid-cols-1 md:grid-cols-12 gap-8 items-start">
          <div className="md:col-span-5 space-y-3">
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-lg bg-red-600 flex items-center justify-center">
                <HeartPulse className="w-5 h-5 text-white" />
              </div>
              <div>
                <p className="font-bold text-white text-base leading-none">HemoConnect</p>
                <p className="text-[11px] text-red-400 font-semibold uppercase tracking-wider mt-0.5">
                  Every Drop Counts. Every Life Matters.
                </p>
              </div>
            </div>
            <p className="text-xs text-slate-400 max-w-sm leading-relaxed">
              {t('tagline')} — privacy-safe donor coordination, quarantine-tracked inventory, and verified digital certificates.
            </p>
          </div>

          <div className="md:col-span-3 space-y-2 text-xs">
            <p className="font-bold text-white uppercase tracking-wider mb-3">Portals</p>
            <div><Link to="/register/donor" className="hover:text-white transition">{t('registerDonor')}</Link></div>
            <div><Link to="/register/hospital" className="hover:text-white transition">{t('registerHospital')}</Link></div>
            <div><Link to="/login" className="hover:text-white transition">{t('login')}</Link></div>
          </div>

          <div className="md:col-span-4 space-y-2 text-xs">
            <p className="font-bold text-white uppercase tracking-wider mb-3">Verification &amp; Standards</p>
            <div><Link to="/verify-certificate" className="text-red-400 hover:text-red-300 font-semibold transition">Verify Digital Certificate (SHA-256)</Link></div>
            <div className="text-slate-400">Role-Based Access Control (Donor • Hospital • Admin)</div>
            <div className="text-slate-400">Multilingual Support: English • हिन्दी • मराठी</div>
          </div>
        </div>
      </footer>
    </div>
  );
}
