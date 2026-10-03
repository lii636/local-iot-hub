import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { createGateway, listGateways, patchGateway } from '../api/gateways';
import {
  createDevice,
  deleteDevice,
  listDevices,
  updateDevice,
} from '../api/devices';
import {
  clearAdminCredentials,
  getAdminCredentials,
  setAdminCredentials,
  verifyAdminCredentials,
} from '../api/adminAuth';
import { ApiError } from '../api/client';
import type { DeviceDTO, GatewayDTO } from '../api/types';
import { DeviceForm, type DeviceFormValues } from '../components/DeviceForm';
import { FlipSwitch } from '../components/FlipSwitch';
import { useI18n } from '../i18n/I18nProvider';

export function AdminPage() {
  const { t } = useI18n();
  const [authenticated, setAuthenticated] = useState(
    () => getAdminCredentials() !== null,
  );
  const [loginUsername, setLoginUsername] = useState('');
  const [loginPassword, setLoginPassword] = useState('');
  const [loginSubmitting, setLoginSubmitting] = useState(false);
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
      setError(
        err instanceof ApiError ? err.message : t('errors.loadGateways'),
      );
    } finally {
      setLoading(false);
    }
  }, [t]);

  const loadDevices = useCallback(
    async (gatewayId: string) => {
      if (!gatewayId) {
        setDevices([]);
        return;
      }
      setDevicesLoading(true);
      setError(null);
      try {
        setDevices(await listDevices(gatewayId));
      } catch (err) {
        setError(
          err instanceof ApiError ? err.message : t('errors.loadDevices'),
        );
      } finally {
        setDevicesLoading(false);
      }
    },
    [t],
  );

  useEffect(() => {
    if (!authenticated) {
      return;
    }
    void loadGateways();
  }, [authenticated, loadGateways]);

  useEffect(() => {
    if (!authenticated) {
      return;
    }
    if (selectedGatewayId) {
      void loadDevices(selectedGatewayId);
    } else {
      setDevices([]);
    }
    setEditing(null);
  }, [authenticated, selectedGatewayId, loadDevices]);

  async function handleLogin(event: FormEvent) {
    event.preventDefault();
    setLoginSubmitting(true);
    setError(null);
    const credentials = {
      username: loginUsername.trim(),
      password: loginPassword,
    };
    try {
      const ok = await verifyAdminCredentials(credentials);
      if (!ok) {
        clearAdminCredentials();
        setError(t('admin.loginFailed'));
        return;
      }
      setAdminCredentials(credentials);
      setLoginPassword('');
      setAuthenticated(true);
    } catch {
      clearAdminCredentials();
      setError(t('admin.loginFailed'));
    } finally {
      setLoginSubmitting(false);
    }
  }

  function handleSignOut() {
    clearAdminCredentials();
    setAuthenticated(false);
    setGateways([]);
    setDevices([]);
    setSelectedGatewayId('');
    setEditing(null);
    setNotice(null);
    setError(null);
  }

  if (!authenticated) {
    return (
      <section>
        <h1 className="page-title">{t('admin.loginTitle')}</h1>
        <p className="page-subtitle">{t('admin.loginSubtitle')}</p>

        {error && <div className="alert alert--error">{error}</div>}

        <div className="panel" style={{ maxWidth: '24rem' }}>
          <form className="stack" onSubmit={(e) => void handleLogin(e)}>
            <div className="field">
              <label htmlFor="admin-username">{t('admin.username')}</label>
              <input
                id="admin-username"
                autoComplete="username"
                required
                value={loginUsername}
                onChange={(e) => setLoginUsername(e.target.value)}
                disabled={loginSubmitting}
              />
            </div>
            <div className="field">
              <label htmlFor="admin-password">{t('admin.password')}</label>
              <input
                id="admin-password"
                type="password"
                autoComplete="current-password"
                required
                value={loginPassword}
                onChange={(e) => setLoginPassword(e.target.value)}
                disabled={loginSubmitting}
              />
            </div>
            <button
              type="submit"
              className="btn btn--primary btn--block"
              disabled={loginSubmitting}
            >
              {t('admin.signIn')}
            </button>
          </form>
        </div>
      </section>
    );
  }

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
        stateUpdatesEnabled: false,
      });
      setGwName('');
      setGwIp('');
      setGwCredentials('');
      setNotice(t('admin.gatewayCreated', { name: created.name }));
      await loadGateways();
      if (created.id) setSelectedGatewayId(created.id);
    } catch (err) {
      setError(
        err instanceof ApiError ? err.message : t('errors.createGateway'),
      );
    } finally {
      setSubmitting(false);
    }
  }

  async function handleSyncToggle(next: boolean) {
    if (!selectedGatewayId) return;
    const previous = gateways;
    setGateways((current) =>
      current.map((gateway) =>
        gateway.id === selectedGatewayId
          ? { ...gateway, stateUpdatesEnabled: next }
          : gateway,
      ),
    );
    setSubmitting(true);
    setError(null);
    try {
      const updated = await patchGateway(selectedGatewayId, {
        stateUpdatesEnabled: next,
      });
      setGateways((current) =>
        current.map((gateway) =>
          gateway.id === updated.id ? updated : gateway,
        ),
      );
    } catch (err) {
      setGateways(previous);
      setError(
        err instanceof ApiError ? err.message : t('errors.updateGateway'),
      );
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDeviceSubmit(values: DeviceFormValues) {
    if (!selectedGatewayId) {
      setError(t('errors.selectGateway'));
      return;
    }
    setSubmitting(true);
    setError(null);
    setNotice(null);
    try {
      if (editing?.id) {
        await updateDevice(selectedGatewayId, editing.id, values);
        setNotice(t('admin.deviceUpdated', { name: values.name }));
        setEditing(null);
      } else {
        await createDevice(selectedGatewayId, values);
        setNotice(t('admin.deviceCreated', { name: values.name }));
      }
      await loadDevices(selectedGatewayId);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : t('errors.deviceSave'));
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(device: DeviceDTO) {
    if (!selectedGatewayId || !device.id) return;
    if (!window.confirm(t('admin.confirmDelete', { name: device.name }))) {
      return;
    }

    setSubmitting(true);
    setError(null);
    setNotice(null);
    try {
      await deleteDevice(selectedGatewayId, device.id);
      setNotice(t('admin.deviceDeleted', { name: device.name }));
      if (editing?.id === device.id) setEditing(null);
      await loadDevices(selectedGatewayId);
    } catch (err) {
      setError(
        err instanceof ApiError ? err.message : t('errors.deleteFailed'),
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <div
        className="row"
        style={{
          alignItems: 'flex-start',
          justifyContent: 'space-between',
          gap: '1rem',
        }}
      >
        <div>
          <h1 className="page-title">{t('admin.title')}</h1>
          <p className="page-subtitle">{t('admin.subtitle')}</p>
        </div>
        <button
          type="button"
          className="btn btn--secondary"
          onClick={handleSignOut}
        >
          {t('admin.signOut')}
        </button>
      </div>

      {error && <div className="alert alert--error">{error}</div>}
      {notice && <div className="alert alert--success">{notice}</div>}

      <div className="admin-layout">
        <div className="panel">
          <h2 className="panel__title">{t('admin.gateways')}</h2>
          {loading ? (
            <div className="alert alert--info">{t('admin.loadingGateways')}</div>
          ) : (
            <>
              <div className="field" style={{ marginBottom: '1rem' }}>
                <label htmlFor="gateway-select">{t('admin.activeGateway')}</label>
                <select
                  id="gateway-select"
                  value={selectedGatewayId}
                  onChange={(e) => setSelectedGatewayId(e.target.value)}
                  disabled={gateways.length === 0}
                >
                  {gateways.length === 0 && (
                    <option value="">{t('admin.noGateways')}</option>
                  )}
                  {gateways.map((gateway) => (
                    <option
                      key={gateway.id ?? gateway.name}
                      value={gateway.id ?? ''}
                    >
                      {gateway.name} ({gateway.ipAddress})
                    </option>
                  ))}
                </select>
              </div>
              {selectedGatewayId && (
                <div
                  className="row"
                  style={{
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    marginBottom: '1rem',
                  }}
                >
                  <div>
                    <div className="field" style={{ margin: 0 }}>
                      <label>{t('admin.stateUpdates')}</label>
                    </div>
                    <p className="device-card__meta" style={{ margin: 0 }}>
                      {t('admin.stateUpdatesHint')}
                    </p>
                  </div>
                  <FlipSwitch
                    on={
                      gateways.find((gateway) => gateway.id === selectedGatewayId)
                        ?.stateUpdatesEnabled ?? false
                    }
                    disabled={submitting}
                    ariaLabel={t('admin.stateUpdates')}
                    onChange={(next) => void handleSyncToggle(next)}
                  />
                </div>
              )}

              <h3 className="panel__title">{t('admin.addGateway')}</h3>
              <form className="stack" onSubmit={handleCreateGateway}>
                <div className="field">
                  <label htmlFor="gw-name">{t('admin.name')}</label>
                  <input
                    id="gw-name"
                    required
                    value={gwName}
                    onChange={(e) => setGwName(e.target.value)}
                    disabled={submitting}
                    placeholder={t('admin.namePlaceholder')}
                  />
                </div>
                <div className="field">
                  <label htmlFor="gw-ip">{t('admin.ipAddress')}</label>
                  <input
                    id="gw-ip"
                    required
                    value={gwIp}
                    onChange={(e) => setGwIp(e.target.value)}
                    disabled={submitting}
                    placeholder={t('admin.ipPlaceholder')}
                    pattern="^(?:(?:25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(?:25[0-5]|2[0-4]\d|[01]?\d\d?)$"
                    title={t('admin.ipv4Title')}
                  />
                </div>
                <div className="field">
                  <label htmlFor="gw-credentials">{t('admin.credentials')}</label>
                  <input
                    id="gw-credentials"
                    required
                    value={gwCredentials}
                    onChange={(e) => setGwCredentials(e.target.value)}
                    disabled={submitting}
                    placeholder={t('admin.credentialsPlaceholder')}
                  />
                </div>
                <p className="device-card__meta" style={{ margin: 0 }}>
                  {t('admin.protocol')}
                </p>
                <button
                  type="submit"
                  className="btn btn--primary btn--block"
                  disabled={submitting}
                >
                  {t('admin.createGateway')}
                </button>
              </form>
            </>
          )}
        </div>

        <div className="panel">
          <h2 className="panel__title">
            {editing
              ? t('admin.editDevice', { name: editing.name })
              : t('admin.addDevice')}
          </h2>
          {!selectedGatewayId ? (
            <div className="alert alert--info">
              {t('admin.selectGatewayFirst')}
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
          <h2 className="panel__title">{t('admin.devices')}</h2>
          {devicesLoading ? (
            <div className="alert alert--info">{t('admin.loadingDevices')}</div>
          ) : devices.length === 0 ? (
            <div className="empty-state">{t('admin.noDevices')}</div>
          ) : (
            <div className="table-wrap">
              <table className="device-table">
                <thead>
                  <tr>
                    <th>{t('admin.colName')}</th>
                    <th>{t('admin.colRoom')}</th>
                    <th>{t('admin.colType')}</th>
                    <th>{t('admin.colPort')}</th>
                    <th>{t('admin.colState')}</th>
                    <th>{t('admin.colActions')}</th>
                  </tr>
                </thead>
                <tbody>
                  {devices.map((device) => (
                    <tr key={device.id ?? device.name}>
                      <td>{device.name}</td>
                      <td>{device.room?.trim() ? device.room : '—'}</td>
                      <td>{device.type}</td>
                      <td>{device.port}</td>
                      <td>
                        {device.state === 'ON'
                          ? t('device.stateOn')
                          : device.state === 'OFF'
                            ? t('device.stateOff')
                            : t('device.stateUnknown')}
                      </td>
                      <td>
                        <div className="actions">
                          <button
                            type="button"
                            className="btn btn--secondary"
                            disabled={submitting}
                            onClick={() => setEditing(device)}
                          >
                            {t('admin.edit')}
                          </button>
                          <button
                            type="button"
                            className="btn btn--danger"
                            disabled={submitting}
                            onClick={() => void handleDelete(device)}
                          >
                            {t('admin.delete')}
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
