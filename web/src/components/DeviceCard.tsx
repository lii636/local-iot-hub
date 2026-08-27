import { useState, type CSSProperties } from 'react';
import type { DeviceDTO, DeviceState } from '../api/types';
import { sendLightCommand } from '../api/lights';
import { ApiError } from '../api/client';
import { useI18n, type MessageKey } from '../i18n/I18nProvider';
import { FlipSwitch } from './FlipSwitch';

interface DeviceCardProps {
  device: DeviceDTO;
}

type BrightnessMode = 'slider' | 'manual';

function stateBadgeClass(state: DeviceDTO['state']): string {
  if (state === 'ON') return 'badge badge--on';
  if (state === 'OFF') return 'badge badge--off';
  return 'badge badge--unknown';
}

function stateLabelKey(state: DeviceState | null | undefined): MessageKey {
  if (state === 'ON') return 'device.stateOn';
  if (state === 'OFF') return 'device.stateOff';
  return 'device.stateUnknown';
}

function initialLevel(device: DeviceDTO): number {
  if (device.level != null) {
    return device.level;
  }
  return 255;
}

function initialOn(device: DeviceDTO): boolean {
  return device.state === 'ON';
}

function clampLevel(value: number): number {
  if (Number.isNaN(value)) return 0;
  return Math.min(255, Math.max(0, Math.round(value)));
}

export function DeviceCard({ device }: DeviceCardProps) {
  const { t } = useI18n();
  const [brightness, setBrightness] = useState(() => initialLevel(device));
  const [brightnessMode, setBrightnessMode] =
    useState<BrightnessMode>('slider');
  const [on, setOn] = useState(() => initialOn(device));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const isDimmable = device.type === 'DIMMABLE_LIGHT';
  const typeLabel = isDimmable
    ? t('device.dimmableLight')
    : t('device.simpleLight');

  async function runSimple(nextOn: boolean) {
    const previous = on;
    setOn(nextOn);
    setBusy(true);
    setError(null);
    try {
      await sendLightCommand(device.name, nextOn ? 'TURN_ON' : 'TURN_OFF');
    } catch (err) {
      setOn(previous);
      setError(
        err instanceof ApiError ? err.message : t('errors.commandFailed'),
      );
    } finally {
      setBusy(false);
    }
  }

  async function applyBrightness() {
    const level = clampLevel(brightness);
    setBrightness(level);
    setBusy(true);
    setError(null);
    try {
      if (level === 0) {
        await sendLightCommand(device.name, 'TURN_OFF');
      } else {
        await sendLightCommand(device.name, 'TURN_ON', level);
      }
    } catch (err) {
      setError(
        err instanceof ApiError ? err.message : t('errors.commandFailed'),
      );
    } finally {
      setBusy(false);
    }
  }

  return (
    <article
      className={`device-card${isDimmable ? '' : ' device-card--simple'}`}
    >
      <div className="device-card__header">
        <div className="device-card__heading">
          <h3 className="device-card__name" title={device.name}>
            {device.name}
          </h3>
          <div className="device-card__meta">
            {typeLabel}
            <span className="device-card__meta-sep" aria-hidden="true">
              ·
            </span>
            <span className={stateBadgeClass(device.state)}>
              {t(stateLabelKey(device.state))}
            </span>
          </div>
        </div>
        {!isDimmable && (
          <FlipSwitch
            on={on}
            disabled={busy}
            ariaLabel={device.name}
            onChange={(next) => void runSimple(next)}
          />
        )}
      </div>

      {isDimmable && (
        <div className="device-card__dimmer">
          <div
            className="brightness-mode"
            role="group"
            aria-label={t('device.inputMode')}
          >
            <button
              type="button"
              className={`brightness-mode__btn${brightnessMode === 'slider' ? ' brightness-mode__btn--active' : ''}`}
              disabled={busy}
              onClick={() => setBrightnessMode('slider')}
            >
              {t('device.sliderMode')}
            </button>
            <button
              type="button"
              className={`brightness-mode__btn${brightnessMode === 'manual' ? ' brightness-mode__btn--active' : ''}`}
              disabled={busy}
              onClick={() => setBrightnessMode('manual')}
            >
              {t('device.manualMode')}
            </button>
          </div>

          <div className="field">
            <div className="device-card__level-row">
              <label htmlFor={`brightness-${device.id}`}>
                {t('device.brightness')}
              </label>
              <span className="device-card__level-value">{brightness}</span>
            </div>
            {brightnessMode === 'slider' ? (
              <input
                id={`brightness-${device.id}`}
                type="range"
                min={0}
                max={255}
                value={brightness}
                onChange={(e) => setBrightness(Number(e.target.value))}
                disabled={busy}
                className="brightness-slider"
                style={
                  {
                    '--slider-progress': `${(brightness / 255) * 100}%`,
                  } as CSSProperties
                }
              />
            ) : (
              <input
                id={`brightness-${device.id}`}
                type="number"
                min={0}
                max={255}
                value={brightness}
                onChange={(e) =>
                  setBrightness(clampLevel(Number(e.target.value)))
                }
                disabled={busy}
              />
            )}
          </div>

          <button
            type="button"
            className="btn btn--primary"
            disabled={busy}
            onClick={() => void applyBrightness()}
          >
            {t('device.apply')}
          </button>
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
