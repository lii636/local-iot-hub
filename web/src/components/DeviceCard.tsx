import { useState } from 'react';
import type { DeviceDTO, SwitchAction } from '../api/types';
import { sendLightCommand } from '../api/lights';
import { ApiError } from '../api/client';
import { useI18n } from '../i18n/I18nProvider';

interface DeviceCardProps {
  device: DeviceDTO;
  gatewayName: string;
}

function stateBadgeClass(state: DeviceDTO['state']): string {
  if (state === 'ON') return 'badge badge--on';
  if (state === 'OFF') return 'badge badge--off';
  return 'badge badge--unknown';
}

function initialLevel(device: DeviceDTO): number {
  if (device.level != null) {
    return device.level;
  }
  return 255;
}

export function DeviceCard({ device, gatewayName }: DeviceCardProps) {
  const { t } = useI18n();
  const [brightness, setBrightness] = useState(() => initialLevel(device));
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const isDimmable = device.type === 'DIMMABLE_LIGHT';

  async function run(action: SwitchAction) {
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      const brightnessArg =
        isDimmable && action === 'TURN_ON' ? brightness : null;
      const response = await sendLightCommand(
        device.name,
        action,
        brightnessArg,
      );
      setMessage(t('device.okStatus', { statusCode: response.statusCode }));
    } catch (err) {
      setError(
        err instanceof ApiError ? err.message : t('errors.commandFailed'),
      );
    } finally {
      setBusy(false);
    }
  }

  return (
    <article className="device-card">
      <div className="device-card__header">
        <div className="device-card__heading">
          <h3 className="device-card__name" title={device.name}>
            {device.name}
          </h3>
          <div className="device-card__meta">
            {gatewayName} · {device.type.replace('_', ' ')} ·{' '}
            {t('device.port', { port: device.port })}
            {isDimmable && device.level != null
              ? ` · ${t('device.levelValue', { level: device.level })}`
              : null}
          </div>
        </div>
        <span className={stateBadgeClass(device.state)}>
          {device.state ?? 'UNKNOWN'}
        </span>
      </div>

      <div className="device-card__brightness">
        {isDimmable ? (
          <div className="field">
            <label htmlFor={`brightness-${device.id}`}>
              {t('device.brightness')}
            </label>
            <input
              id={`brightness-${device.id}`}
              type="number"
              min={0}
              max={255}
              value={brightness}
              onChange={(e) => setBrightness(Number(e.target.value))}
              disabled={busy}
            />
          </div>
        ) : null}
      </div>

      <div className="device-card__actions row">
        <button
          type="button"
          className="btn btn--primary"
          disabled={busy}
          onClick={() => run('TURN_ON')}
        >
          {t('device.on')}
        </button>
        <button
          type="button"
          className="btn btn--secondary"
          disabled={busy}
          onClick={() => run('TURN_OFF')}
        >
          {t('device.off')}
        </button>
        {!isDimmable ? (
          <button
            type="button"
            className="btn btn--ghost"
            disabled={busy}
            onClick={() => run('TOGGLE')}
          >
            {t('device.toggle')}
          </button>
        ) : null}
      </div>

      <div className="device-card__feedback">
        {error && <div className="alert alert--error">{error}</div>}
        {message && !error && (
          <div className="alert alert--success">{message}</div>
        )}
      </div>
    </article>
  );
}
