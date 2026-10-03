import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import { I18nProvider } from './i18n/I18nProvider';
import { webLogger } from './lib/logger';
import { ThemeProvider } from './theme/ThemeProvider';
import './styles/global.css';
import './styles/layout.css';

const rootEl = document.getElementById('root');
if (!rootEl) {
  webLogger.error('Bootstrap failed: #root element missing');
  throw new Error('Root element #root not found');
}

webLogger.info('Bootstrapping web app');

createRoot(rootEl).render(
  <StrictMode>
    <ThemeProvider>
      <I18nProvider>
        <App />
      </I18nProvider>
    </ThemeProvider>
  </StrictMode>,
);
