export type Locale = 'en' | 'ru';
export type Theme = 'dark' | 'light';

export const LOCALE_STORAGE_KEY = 'shm-locale';
export const THEME_STORAGE_KEY = 'shm-theme';

export const DEFAULT_LOCALE: Locale = 'en';
export const DEFAULT_THEME: Theme = 'dark';

export function isLocale(value: string | null): value is Locale {
  return value === 'en' || value === 'ru';
}

export function isTheme(value: string | null): value is Theme {
  return value === 'dark' || value === 'light';
}
