import { useEffect, useState, type FormEvent } from 'react';
import type { DeviceDTO, DeviceType } from '../api/types';
import { useI18n } from '../i18n/I18nProvider';

export interface DeviceFormValues {
  type: DeviceType;
  name: string;
  port: number;
  room: string;
}

interface DeviceFormProps {
  initial?: DeviceDTO | null;
  submitting?: boolean;
  onSubmit: (values: DeviceFormValues) => Promise<void> | void;
  onCancel?: () => void;
}

const empty: DeviceFormValues = {
  type: 'SIMPLE_LIGHT',
  name: '',
  port: 0,
  room: '',
};

export function DeviceForm({
  initial,
  submitting = false,
  onSubmit,
  onCancel,
}: DeviceFormProps) {
  const { t } = useI18n();
  const [values, setValues] = useState<DeviceFormValues>(empty);

  useEffect(() => {
    if (initial) {
      setValues({
        type: initial.type,
        name: initial.name,
        port: initial.port,
        room: initial.room ?? '',
      });
    } else {
      setValues(empty);
    }
  }, [initial]);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    await onSubmit({
      ...values,
      room: values.room.trim(),
    });
  }

  return (
    <form className="stack" onSubmit={handleSubmit}>
      <div className="field">
        <label htmlFor="device-name">{t('device.name')}</label>
        <input
          id="device-name"
          required
          value={values.name}
          onChange={(e) => setValues((v) => ({ ...v, name: e.target.value }))}
          disabled={submitting}
          placeholder={t('device.namePlaceholder')}
        />
      </div>

      <div className="field">
        <label htmlFor="device-type">{t('device.type')}</label>
        <select
          id="device-type"
          value={values.type}
          onChange={(e) =>
            setValues((v) => ({
              ...v,
              type: e.target.value as DeviceType,
            }))
          }
          disabled={submitting}
        >
          <option value="SIMPLE_LIGHT">{t('device.simpleLight')}</option>
          <option value="DIMMABLE_LIGHT">{t('device.dimmableLight')}</option>
        </select>
      </div>

      <div className="field">
        <label htmlFor="device-port">{t('device.portLabel')}</label>
        <input
          id="device-port"
          type="number"
          required
          min={0}
          value={values.port}
          onChange={(e) =>
            setValues((v) => ({ ...v, port: Number(e.target.value) }))
          }
          disabled={submitting}
        />
      </div>

      <div className="field">
        <label htmlFor="device-room">{t('device.room')}</label>
        <input
          id="device-room"
          value={values.room}
          onChange={(e) => setValues((v) => ({ ...v, room: e.target.value }))}
          disabled={submitting}
          placeholder={t('device.roomPlaceholder')}
        />
      </div>

      <div className="row form-actions">
        <button
          type="submit"
          className="btn btn--primary"
          disabled={submitting}
        >
          {initial ? t('device.saveChanges') : t('device.createDevice')}
        </button>
        {onCancel && (
          <button
            type="button"
            className="btn btn--ghost"
            onClick={onCancel}
            disabled={submitting}
          >
            {t('device.cancel')}
          </button>
        )}
      </div>
    </form>
  );
}
