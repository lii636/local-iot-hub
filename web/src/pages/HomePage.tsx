import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { listGateways } from '../api/gateways';
import { listDevices } from '../api/devices';
import { ApiError } from '../api/client';
import type { DeviceDTO, DeviceType, GatewayDTO } from '../api/types';
import { DeviceCard } from '../components/DeviceCard';
import { useI18n } from '../i18n/I18nProvider';

interface DeviceWithGateway {
  device: DeviceDTO;
  gateway: GatewayDTO;
}

interface RoomGroup {
  key: string;
  title: string;
  items: DeviceWithGateway[];
}

interface TypeSubsection {
  type: DeviceType;
  title: string;
  items: DeviceWithGateway[];
}

const UNASSIGNED_KEY = '';

const TYPE_ORDER: DeviceType[] = ['SIMPLE_LIGHT', 'DIMMABLE_LIGHT'];

function roomKey(device: DeviceDTO): string {
  return device.room?.trim() ?? UNASSIGNED_KEY;
}

function groupByRoom(
  items: DeviceWithGateway[],
  unassignedLabel: string,
): RoomGroup[] {
  const groups = new Map<string, DeviceWithGateway[]>();
  for (const item of items) {
    const key = roomKey(item.device);
    const list = groups.get(key);
    if (list) {
      list.push(item);
    } else {
      groups.set(key, [item]);
    }
  }

  const keys = [...groups.keys()].sort((a, b) => {
    if (a === UNASSIGNED_KEY) return 1;
    if (b === UNASSIGNED_KEY) return -1;
    return a.localeCompare(b, undefined, { sensitivity: 'base' });
  });

  return keys.map((key) => ({
    key,
    title: key === UNASSIGNED_KEY ? unassignedLabel : key,
    items: groups.get(key)!,
  }));
}

function groupByType(
  items: DeviceWithGateway[],
  typeLabel: (type: DeviceType) => string,
): TypeSubsection[] {
  return TYPE_ORDER.map((type) => ({
    type,
    title: typeLabel(type),
    items: items.filter((item) => item.device.type === type),
  })).filter((section) => section.items.length > 0);
}

export function HomePage() {
  const { t } = useI18n();
  const [items, setItems] = useState<DeviceWithGateway[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [expandedRooms, setExpandedRooms] = useState<Set<string>>(
    () => new Set(),
  );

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
      setError(
        err instanceof ApiError ? err.message : t('errors.loadDevices'),
      );
    } finally {
      setLoading(false);
    }
  }, [t]);

  useEffect(() => {
    void load();
  }, [load]);

  const roomGroups = groupByRoom(items, t('home.unassignedRoom'));

  function typeLabel(type: DeviceType): string {
    return type === 'DIMMABLE_LIGHT'
      ? t('device.dimmableLight')
      : t('device.simpleLight');
  }

  function toggleRoom(key: string) {
    setExpandedRooms((prev) => {
      const next = new Set(prev);
      if (next.has(key)) next.delete(key);
      else next.add(key);
      return next;
    });
  }

  return (
    <section>
      <div className="row" style={{ justifyContent: 'space-between' }}>
        <div>
          <h1 className="page-title">{t('home.title')}</h1>
          <p className="page-subtitle">{t('home.subtitle')}</p>
        </div>
        <button
          type="button"
          className="btn btn--secondary"
          onClick={() => void load()}
          disabled={loading}
        >
          {t('home.refresh')}
        </button>
      </div>

      {error && <div className="alert alert--error">{error}</div>}

      {loading && (
        <div className="alert alert--info">{t('home.loading')}</div>
      )}

      {!loading && !error && items.length === 0 && (
        <div className="panel empty-state">
          <p>{t('home.emptyTitle')}</p>
          <p>
            {t('home.emptyBodyBefore')}{' '}
            <Link to="/admin">{t('nav.admin')}</Link>{' '}
            {t('home.emptyBodyAfter')}
          </p>
        </div>
      )}

      {!loading && items.length > 0 && (
        <div className="room-sections">
          {roomGroups.map((group) => {
            const sectionKey = group.key || 'unassigned';
            const expanded = expandedRooms.has(sectionKey);
            const typeSections = groupByType(group.items, typeLabel);
            return (
              <section key={sectionKey} className="room-section">
                <button
                  type="button"
                  className="room-section__toggle"
                  aria-expanded={expanded}
                  onClick={() => toggleRoom(sectionKey)}
                >
                  <span
                    className={`room-section__chevron${expanded ? ' room-section__chevron--open' : ''}`}
                    aria-hidden="true"
                  />
                  <span className="room-section__title">{group.title}</span>
                  <span className="room-section__count">
                    {t('home.deviceCount', { count: group.items.length })}
                  </span>
                </button>
                {expanded && (
                  <div className="room-section__body">
                    {typeSections.map((typeSection) => (
                      <div
                        key={typeSection.type}
                        className="device-type-section"
                      >
                        <h4 className="device-type-section__title">
                          {typeSection.title}
                        </h4>
                        <div className="device-grid">
                          {typeSection.items.map(({ device, gateway }) => (
                            <DeviceCard
                              key={
                                device.id ?? `${gateway.id}-${device.name}`
                              }
                              device={device}
                            />
                          ))}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </section>
            );
          })}
        </div>
      )}
    </section>
  );
}
