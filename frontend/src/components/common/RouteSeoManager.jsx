import { useEffect } from 'react';
import { useLocation } from 'react-router-dom';

const SITE_URL = (import.meta.env.VITE_SITE_URL || 'https://hemoconnect.pages.dev').replace(/\/+$/, '');

const PUBLIC_SEO = {
  '/': {
    title: 'HemoConnect – Smart Blood Donation Network',
    description:
      'HemoConnect connects voluntary blood donors, verified hospitals, and licensed blood banks with real-time emergency alerts, component compatibility matching, and verifiable donation certificates.',
  },
  '/login': {
    title: 'Sign In | HemoConnect',
    description: 'Sign in to your HemoConnect Donor, Hospital, or Administrator portal.',
  },
  '/register/donor': {
    title: 'Donor Registration | HemoConnect',
    description:
      'Register as a voluntary blood donor on HemoConnect with privacy-safe approximate location matching and a QR digital donor ID.',
  },
  '/register/hospital': {
    title: 'Hospital & Blood Bank Registration | HemoConnect',
    description:
      'Register a licensed hospital or blood bank on HemoConnect for emergency donor dispatch and quarantine-tracked blood inventory.',
  },
  '/verify-certificate': {
    title: 'Verify Digital Donation Certificate | HemoConnect',
    description:
      'Verify the authenticity of a HemoConnect SHA-256 digital blood donation certificate.',
  },
};

function upsertMeta(name, content) {
  let tag = document.querySelector(`meta[name="${name}"]`);
  if (!tag) {
    tag = document.createElement('meta');
    tag.setAttribute('name', name);
    document.head.appendChild(tag);
  }
  tag.setAttribute('content', content);
}

function upsertCanonical(href) {
  let link = document.querySelector('link[rel="canonical"]');
  if (!link) {
    link = document.createElement('link');
    link.setAttribute('rel', 'canonical');
    document.head.appendChild(link);
  }
  link.setAttribute('href', href);
}

/**
 * Updates page titles, descriptions, canonical URLs, and enforces noindex on
 * private donor, hospital, admin, and chatbot portals.
 */
export function RouteSeoManager() {
  const { pathname } = useLocation();

  useEffect(() => {
    const publicMeta = PUBLIC_SEO[pathname];
    if (publicMeta) {
      document.title = publicMeta.title;
      upsertMeta('description', publicMeta.description);
      upsertMeta('robots', 'index, follow');
      upsertCanonical(`${SITE_URL}${pathname === '/' ? '/' : pathname}`);
    } else {
      document.title = 'Portal | HemoConnect';
      upsertMeta('description', 'HemoConnect authenticated healthcare coordination portal.');
      upsertMeta('robots', 'noindex, nofollow, noarchive');
      upsertCanonical(`${SITE_URL}/`);
    }
  }, [pathname]);

  return null;
}
