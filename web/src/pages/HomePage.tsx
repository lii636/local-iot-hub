import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { listGateways } from '../api/gateways';
import { listDevices } from '../api/devices';
import { ApiError } from '../api/client';
import type { DeviceDTO, GatewayDTO } from '../api/types';
import { DeviceCard } from '../components/DeviceCard';

interface DeviceWithGateway {
  device: DeviceDTO;
  gateway: GatewayDTO;
}

export function HomePage() {
  const [items, setItems] = useState<DeviceWithGateway[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const gateways = await listGateways();
      const nested = await Promise.all(
        gateways.map(async (gateway) => {
          if (!gateway.id) return [];
          const devices = await listDevices(gateway.id);
          return devices.map((device) => ({ device, gateway }));
        }),
      );
      setItems(nested.flat());
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Failed to load devices');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  return (
    <section>
      <div className="row" style={{ justifyContent: 'space-between' }}>
        <div>
          <h1 className="page-title">Home</h1>
          <p className="page-subtitle">
            Control lights across your gateways.
          </p>
        </div>
        <button
          type="button"
          className="btn btn--secondary"
          onClick={() => void load()}
          disabled={loading}
        >
          Refresh
        </button>
      </div>

      {error && <div className="alert alert--error">{error}</div>}

      {loading && (
        <div className="alert alert--info">Loading devices…</div>
      )}

      {!loading && !error && items.length === 0 && (
        <div className="panel empty-state">
          <p>No devices yet.</p>
          <p>
            Go to <Link to="/admin">Admin</Link> to add a gateway and devices.
          </p>
        </div>
      )}

      {!loading && items.length > 0 && (
        <div className="device-grid">
          {items.map(({ device, gateway }) => (
            <DeviceCard
              key={device.id ?? `${gateway.id}-${device.name}`}
              device={device}
              gatewayName={gateway.name}
            />
          ))}
        </div>
      )}
    </section>
  );
}
