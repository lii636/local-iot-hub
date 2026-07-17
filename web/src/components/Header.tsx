import { NavLink } from 'react-router-dom';
import { useI18n } from '../i18n/I18nProvider';
import { useTheme } from '../theme/ThemeProvider';

function navClass({ isActive }: { isActive: boolean }): string {
  return isActive ? 'active' : '';
}

export function Header() {
  const { locale, setLocale, t } = useI18n();
  const { theme, setTheme } = useTheme();

  return (
    <header className="app-header">
      <div className="app-header__inner">
        <NavLink to="/" className="app-header__brand" end>
          {t('brand')}
        </NavLink>
        <div className="app-header__controls">
          <nav className="app-nav" aria-label={t('nav.main')}>
            <NavLink to="/" className={navClass} end>
              {t('nav.home')}
            </NavLink>
            <NavLink to="/admin" className={navClass}>
              {t('nav.admin')}
            </NavLink>
          </nav>
          <div
            className="segmented"
            role="group"
            aria-label={t('prefs.language')}
          >
            <button
              type="button"
              className="segmented__btn"
              aria-pressed={locale === 'en'}
              onClick={() => setLocale('en')}
            >
              {t('prefs.en')}
            </button>
            <button
              type="button"
              className="segmented__btn"
              aria-pressed={locale === 'ru'}
              onClick={() => setLocale('ru')}
            >
              {t('prefs.ru')}
            </button>
          </div>
          <div className="segmented" role="group" aria-label={t('prefs.theme')}>
            <button
              type="button"
              className="segmented__btn"
              aria-pressed={theme === 'dark'}
              onClick={() => setTheme('dark')}
            >
              {t('prefs.dark')}
            </button>
            <button
              type="button"
              className="segmented__btn"
              aria-pressed={theme === 'light'}
              onClick={() => setTheme('light')}
            >
              {t('prefs.light')}
            </button>
          </div>
        </div>
      </div>
    </header>
  );
}
