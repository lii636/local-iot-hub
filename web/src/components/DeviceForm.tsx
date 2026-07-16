import { useEffect, useState, type FormEvent } from 'react';
import type { DeviceDTO } from '../api/types';

export interface DeviceFormValues {
  type: 'SIMPLE_LIGHT';
  name: string;
  port: number;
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
};

export function DeviceForm({
  initial,
  submitting = false,
  onSubmit,
  onCancel,
}: DeviceFormProps) {
  const [values, setValues] = useState<DeviceFormValues>(empty);

  useEffect(() => {
    if (initial) {
      setValues({
        type: 'SIMPLE_LIGHT',
        name: initial.name,
        port: initial.port,
      });
    } else {
      setValues(empty);
    }
  }, [initial]);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    await onSubmit(values);
  }

  return (
    <form className="stack" onSubmit={handleSubmit}>
      <div className="field">
        <label htmlFor="device-name">Name</label>
        <input
          id="device-name"
          required
          value={values.name}
          onChange={(e) => setValues((v) => ({ ...v, name: e.target.value }))}
          disabled={submitting}
          placeholder="Living room light"
        />
      </div>

      <div className="field">
        <label htmlFor="device-type">Type</label>
        <select id="device-type" value={values.type} disabled>
          <option value="SIMPLE_LIGHT">Simple light</option>
        </select>
      </div>

      <div className="field">
        <label htmlFor="device-port">Port</label>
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

      <div className="row form-actions">
        <button
          type="submit"
          className="btn btn--primary"
          disabled={submitting}
        >
          {initial ? 'Save changes' : 'Create device'}
        </button>
        {onCancel && (
          <button
            type="button"
            className="btn btn--ghost"
            onClick={onCancel}
            disabled={submitting}
          >
            Cancel
          </button>
        )}
      </div>
    </form>
  );
}
