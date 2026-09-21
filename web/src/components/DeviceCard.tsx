import { useEffect, useState, type CSSProperties } from 'react';
import type { DeviceDTO } from '../api/types';
import { sendLightCommand } from '../api/lights';
import { ApiError } from '../api/client';
import { useI18n } from '../i18n/I18nProvider';
import { FlipSwitch } from './FlipSwitch';

interface DeviceCardProps {
  device: DeviceDTO;
  onAfterCommand?: () => void;
}

function clampLevel(value: number): number {
  if (Number.isNaN(value)) return 1;
  return Math.min(255, Math.max(1, Math.round(value)));
}

function restoreLevel(device: DeviceDTO): number {
  if (device.state === 'ON' && device.level != null && device.level > 0) {
    return clampLevel(device.level);
  }
  if (device.lastNonZeroLevel != null && device.lastNonZeroLevel > 0) {
    return clampLevel(device.lastNonZeroLevel);
  }
  if (device.level != null && device.level > 0) {
    return clampLevel(device.level);
  }
  return 255;
}

export function DeviceCard({ device, onAfterCommand }: DeviceCardProps) {
  const { t } = useI18n();
  const [brightness, setBrightness] = useState(() => restoreLevel(device));
  const [on, setOn] = useState(() => device.state === 'ON');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const isDimmable = device.type === 'DIMMABLE_LIGHT';
  const typeLabel = isDimmable
    ? t('device.dimmableLight')
    : t('device.simpleLight');

  useEffect(() => {
    setOn(device.state === 'ON');
    setBrightness(restoreLevel(device));
  }, [device.state, device.level, device.lastNonZeroLevel]);

  async function runCommand(
    action: 'TURN_ON' | 'TURN_OFF',
    level?: number,
    revert?: () => void,
  ) {
    setBusy(true);
    setError(null);
    try {
      await sendLightCommand(device.gatewayId!, device.id!, action, level);
      onAfterCommand?.();
    } catch (err) {
      revert?.();
      setError(
        err instanceof ApiError ? err.message : t('errors.commandFailed'),
      );
    } finally {
      setBusy(false);
    }
  }

  async function runToggle(nextOn: boolean) {
    const previousOn = on;
    const previousBrightness = brightness;
    setOn(nextOn);
    if (nextOn && isDimmable) {
      const level = clampLevel(device.lastNonZeroLevel ?? 255);
      setBrightness(level);
      await runCommand('TURN_ON', level, () => {
        setOn(previousOn);
        setBrightness(previousBrightness);
      });
      return;
    }
    await runCommand(nextOn ? 'TURN_ON' : 'TURN_OFF', undefined, () => {
      setOn(previousOn);
    });
  }

  async function commitBrightness() {
    if (busy) return;
    const level = clampLevel(brightness);
    setBrightness(level);
    const previousOn = on;
    const previousBrightness = brightness;
    setOn(true);
    await runCommand('TURN_ON', level, () => {
      setOn(previousOn);
      setBrightness(previousBrightness);
    });
  }

  return (
    <article
      className={`device-card${isDimmable && on ? '' : ' device-card--simple'}`}
    >
      <div className="device-card__header">
        <div className="device-card__heading">
          <h3 className="device-card__name" title={device.name}>
            {device.name}
          </h3>
          <div className="device-card__meta">{typeLabel}</div>
        </div>
        <FlipSwitch
          on={on}
          disabled={busy}
          ariaLabel={device.name}
          onChange={(next) => void runToggle(next)}
        />
      </div>

      {isDimmable && on && (
        <div className="device-card__dimmer">
          <div className="field">
            <div className="device-card__level-row">
              <label htmlFor={`brightness-${device.id}`}>
                {t('device.brightness')}
              </label>
              <span className="device-card__level-value">{brightness}</span>
            </div>
            <input
              id={`brightness-${device.id}`}
              type="range"
              min={1}
              max={255}
              value={brightness}
              onChange={(e) => setBrightness(Number(e.target.value))}
              onPointerUp={() => void commitBrightness()}
              disabled={busy}
              className="brightness-slider"
              style={
                {
                  '--slider-progress': `${(brightness / 255) * 100}%`,
                } as CSSProperties
              }
            />
          </div>
        </div>
      )}

      {error && (
        <div className="device-card__feedback">
          <div className="alert alert--error">{error}</div>
        </div>
      )}
    </article>
  );
}
