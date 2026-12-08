import React, { createContext, useContext, useState } from 'react';
import { translations } from '../i18n/translations';
import { authApi } from '../api/endpoints';

const LanguageContext = createContext(null);

const getStorage = () => {
  try {
    return typeof window !== 'undefined' && window.localStorage ? window.localStorage : null;
  } catch {
    return null;
  }
};

export function LanguageProvider({ children }) {
  const [lang, setLang] = useState(() => getStorage()?.getItem('hc_lang') || 'en');

  const changeLanguage = async (nextLang) => {
    setLang(nextLang);
    const storage = getStorage();
    storage?.setItem('hc_lang', nextLang);
    if (storage?.getItem('hc_token')) {
      try {
        await authApi.updateLanguage(nextLang);
      } catch {
        // Non-blocking preference sync
      }
    }
  };

  const t = (key) => translations[lang]?.[key] || translations.en[key] || key;

  return (
    <LanguageContext.Provider value={{ lang, changeLanguage, t }}>
      {children}
    </LanguageContext.Provider>
  );
}

export const useLanguage = () => useContext(LanguageContext);
