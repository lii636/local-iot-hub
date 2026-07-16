import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { createGateway, listGateways } from '../api/gateways';
import {
  createDevice,
  deleteDevice,
  listDevices,
  updateDevice,
} from '../api/devices';
import { ApiError } from '../api/client';
import type { DeviceDTO, GatewayDTO } from '../api/types';
import { DeviceForm, type DeviceFormValues } from '../components/DeviceForm';

export function AdminPage() {
  const [gateways, setGateways] = useState<GatewayDTO[]>([]);
  const [selectedGatewayId, setSelectedGatewayId] = useState<string>('');
  const [devices, setDevices] = useState<DeviceDTO[]>([]);
  const [editing, setEditing] = useState<DeviceDTO | null>(null);
  const [loading, setLoading] = useState(true);
  const [devicesLoading, setDevicesLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [gwName, setGwName] = useState('');
  const [gwIp, setGwIp] = useState('');
  const [gwCredentials, setGwCredentials] = useState('');

  const loadGateways = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const list = await listGateways();
      setGateways(list);
      setSelectedGatewayId((current) => {
        if (current && list.some((g) => g.id === current)) return current;
        return list[0]?.id ?? '';
      });
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Failed to load gateways');
    } finally {
      setLoading(false);
    }
  }, []);

  const loadDevices = useCallback(async (gatewayId: string) => {
    if (!gatewayId) {
      setDevices([]);
      return;
    }
    setDevicesLoading(true);
    setError(null);
    try {
      setDevices(await listDevices(gatewayId));
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Failed to load devices');
    } finally {
      setDevicesLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadGateways();
  }, [loadGateways]);

  useEffect(() => {
    if (selectedGatewayId) {
      void loadDevices(selectedGatewayId);
    } else {
      setDevices([]);
    }
    setEditing(null);
  }, [selectedGatewayId, loadDevices]);

  async function handleCreateGateway(event: FormEvent) {
    event.preventDefault();
    setSubmitting(true);
    setError(null);
    setNotice(null);
    try {
      const created = await createGateway({
        name: gwName.trim(),
        ipAddress: gwIp.trim(),
        protocol: 'MEGA_D',
        credentials: gwCredentials,
      });
      setGwName('');
      setGwIp('');
      setGwCredentials('');
      setNotice(`Gateway “${created.name}” created.`);
      await loadGateways();
      if (created.id) setSelectedGatewayId(created.id);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Failed to create gateway');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDeviceSubmit(values: DeviceFormValues) {
    if (!selectedGatewayId) {
      setError('Select a gateway first.');
      return;
    }
    setSubmitting(true);
    setError(null);
    setNotice(null);
    try {
      if (editing?.id) {
        await updateDevice(selectedGatewayId, editing.id, values);
        setNotice(`Device “${values.name}” updated.`);
        setEditing(null);
      } else {
        await createDevice(selectedGatewayId, values);
        setNotice(`Device “${values.name}” created.`);
      }
      await loadDevices(selectedGatewayId);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Device save failed');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(device: DeviceDTO) {
    if (!selectedGatewayId || !device.id) return;
    if (!window.confirm(`Delete device “${device.name}”?`)) return;

    setSubmitting(true);
    setError(null);
    setNotice(null);
    try {
      await deleteDevice(selectedGatewayId, device.id);
      setNotice(`Device “${device.name}” deleted.`);
      if (editing?.id === device.id) setEditing(null);
      await loadDevices(selectedGatewayId);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Delete failed');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <h1 className="page-title">Admin</h1>
      <p className="page-subtitle">
        Manage gateways and device CRUD for the selected gateway.
      </p>

      {error && <div className="alert alert--error">{error}</div>}
      {notice && <div className="alert alert--success">{notice}</div>}

      <div className="admin-layout">
        <div className="panel">
          <h2 className="panel__title">Gateways</h2>
          {loading ? (
            <div className="alert alert--info">Loading gateways…</div>
          ) : (
            <>
              <div className="field" style={{ marginBottom: '1rem' }}>
                <label htmlFor="gateway-select">Active gateway</label>
                <select
                  id="gateway-select"
                  value={selectedGatewayId}
                  onChange={(e) => setSelectedGatewayId(e.target.value)}
                  disabled={gateways.length === 0}
                >
                  {gateways.length === 0 && (
                    <option value="">No gateways</option>
                  )}
                  {gateways.map((gateway) => (
                    <option key={gateway.id ?? gateway.name} value={gateway.id ?? ''}>
                      {gateway.name} ({gateway.ipAddress})
                    </option>
                  ))}
                </select>
              </div>

              <h3 className="panel__title">Add gateway</h3>
              <form className="stack" onSubmit={handleCreateGateway}>
                <div className="field">
                  <label htmlFor="gw-name">Name</label>
                  <input
                    id="gw-name"
                    required
                    value={gwName}
                    onChange={(e) => setGwName(e.target.value)}
                    disabled={submitting}
                    placeholder="Main controller"
                  />
                </div>
                <div className="field">
                  <label htmlFor="gw-ip">IP address</label>
                  <input
                    id="gw-ip"
                    required
                    value={gwIp}
                    onChange={(e) => setGwIp(e.target.value)}
                    disabled={submitting}
                    placeholder="192.168.0.14"
                    pattern="^(?:(?:25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(?:25[0-5]|2[0-4]\d|[01]?\d\d?)$"
                    title="IPv4 address"
                  />
                </div>
                <div className="field">
                  <label htmlFor="gw-credentials">Credentials</label>
                  <input
                    id="gw-credentials"
                    required
                    value={gwCredentials}
                    onChange={(e) => setGwCredentials(e.target.value)}
                    disabled={submitting}
                    placeholder="password"
                  />
                </div>
                <p className="device-card__meta" style={{ margin: 0 }}>
                  Protocol: MEGA_D
                </p>
                <button
                  type="submit"
                  className="btn btn--primary btn--block"
                  disabled={submitting}
                >
                  Create gateway
                </button>
              </form>
            </>
          )}
        </div>

        <div className="panel">
          <h2 className="panel__title">
            {editing ? `Edit “${editing.name}”` : 'Add device'}
          </h2>
          {!selectedGatewayId ? (
            <div className="alert alert--info">
              Create or select a gateway to manage devices.
            </div>
          ) : (
            <DeviceForm
              initial={editing}
              submitting={submitting}
              onSubmit={handleDeviceSubmit}
              onCancel={editing ? () => setEditing(null) : undefined}
            />
          )}
        </div>

        <div className="panel panel--full">
          <h2 className="panel__title">Devices</h2>
          {devicesLoading ? (
            <div className="alert alert--info">Loading devices…</div>
          ) : devices.length === 0 ? (
            <div className="empty-state">No devices for this gateway.</div>
          ) : (
            <div className="table-wrap">
              <table className="device-table">
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Type</th>
                    <th>Port</th>
                    <th>State</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {devices.map((device) => (
                    <tr key={device.id ?? device.name}>
                      <td>{device.name}</td>
                      <td>{device.type}</td>
                      <td>{device.port}</td>
                      <td>{device.state ?? 'UNKNOWN'}</td>
                      <td>
                        <div className="actions">
                          <button
                            type="button"
                            className="btn btn--secondary"
                            disabled={submitting}
                            onClick={() => setEditing(device)}
                          >
                            Edit
                          </button>
                          <button
                            type="button"
                            className="btn btn--danger"
                            disabled={submitting}
                            onClick={() => void handleDelete(device)}
                          >
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}
