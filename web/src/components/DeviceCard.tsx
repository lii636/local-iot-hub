import { useState } from 'react';
import type { DeviceDTO, SwitchAction } from '../api/types';
import { sendLightCommand } from '../api/lights';
import { ApiError } from '../api/client';

interface DeviceCardProps {
  device: DeviceDTO;
  gatewayName: string;
}

function stateBadgeClass(state: DeviceDTO['state']): string {
  if (state === 'ON') return 'badge badge--on';
  if (state === 'OFF') return 'badge badge--off';
  return 'badge badge--unknown';
}

export function DeviceCard({ device, gatewayName }: DeviceCardProps) {
  const [brightness, setBrightness] = useState(100);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const isDimmable = device.type === 'DIMMABLE_LIGHT';

  async function run(action: SwitchAction) {
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      const response = await sendLightCommand(
        device.name,
        action,
        isDimmable ? brightness : null,
      );
      setMessage(`OK (${response.statusCode})`);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Command failed');
    } finally {
      setBusy(false);
    }
  }

  return (
    <article className="device-card">
      <div className="device-card__header">
        <div>
          <h3 className="device-card__name">{device.name}</h3>
          <div className="device-card__meta">
            {gatewayName} · {device.type.replace('_', ' ')} · port {device.port}
          </div>
        </div>
        <span className={stateBadgeClass(device.state)}>
          {device.state ?? 'UNKNOWN'}
        </span>
      </div>

      {isDimmable && (
        <div className="field">
          <label htmlFor={`brightness-${device.id}`}>Brightness</label>
          <input
            id={`brightness-${device.id}`}
            type="number"
            min={0}
            max={100}
            value={brightness}
            onChange={(e) => setBrightness(Number(e.target.value))}
            disabled={busy}
          />
        </div>
      )}

      <div className="row">
        <button
          type="button"
          className="btn btn--primary"
          disabled={busy}
          onClick={() => run('TURN_ON')}
        >
          On
        </button>
        <button
          type="button"
          className="btn btn--secondary"
          disabled={busy}
          onClick={() => run('TURN_OFF')}
        >
          Off
        </button>
        <button
          type="button"
          className="btn btn--ghost"
          disabled={busy}
          onClick={() => run('TOGGLE')}
        >
          Toggle
        </button>
      </div>

      {error && <div className="alert alert--error">{error}</div>}
      {message && !error && (
        <div className="alert alert--success">{message}</div>
      )}
    </article>
  );
}
