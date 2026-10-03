type LogLevel = 'TRACE' | 'DEBUG' | 'INFO' | 'WARN' | 'ERROR';

const LEVEL_ORDER: Record<LogLevel, number> = {
  TRACE: 10,
  DEBUG: 20,
  INFO: 30,
  WARN: 40,
  ERROR: 50,
};

function envLevel(): LogLevel {
  const raw = (import.meta.env.VITE_LOG_LEVEL as string | undefined)?.toUpperCase();
  if (raw && raw in LEVEL_ORDER) {
    return raw as LogLevel;
  }
  return 'INFO';
}

function envFormat(): 'human' | 'json' {
  const raw = (import.meta.env.VITE_LOG_FORMAT as string | undefined)?.toLowerCase();
  return raw === 'json' ? 'json' : 'human';
}

function enabled(level: LogLevel): boolean {
  return LEVEL_ORDER[level] >= LEVEL_ORDER[envLevel()];
}

function emit(module: string, level: LogLevel, msg: string, fields?: Record<string, unknown>): void {
  if (!enabled(level)) {
    return;
  }

  const ts = new Date().toISOString();
  const payload = { ts, level, module, msg, ...fields };

  if (envFormat() === 'json') {
    const line = payload;
    switch (level) {
      case 'ERROR':
        console.error(line);
        break;
      case 'WARN':
        console.warn(line);
        break;
      default:
        console.log(line);
    }
    return;
  }

  const prefix = `${ts} ${level.padEnd(5)} [${module}] ${msg}`;
  switch (level) {
    case 'ERROR':
      console.error(prefix, fields ?? '');
      break;
    case 'WARN':
      console.warn(prefix, fields ?? '');
      break;
    default:
      console.log(prefix, fields ?? '');
  }
}

export interface Logger {
  trace: (msg: string, fields?: Record<string, unknown>) => void;
  debug: (msg: string, fields?: Record<string, unknown>) => void;
  info: (msg: string, fields?: Record<string, unknown>) => void;
  warn: (msg: string, fields?: Record<string, unknown>) => void;
  error: (msg: string, fields?: Record<string, unknown>) => void;
}

/** Browser console logger. Intentionally not written to logs/ on disk. */
export function createLogger(module = 'web'): Logger {
  return {
    trace: (msg, fields) => emit(module, 'TRACE', msg, fields),
    debug: (msg, fields) => emit(module, 'DEBUG', msg, fields),
    info: (msg, fields) => emit(module, 'INFO', msg, fields),
    warn: (msg, fields) => emit(module, 'WARN', msg, fields),
    error: (msg, fields) => emit(module, 'ERROR', msg, fields),
  };
}

export const webLogger = createLogger('web');
