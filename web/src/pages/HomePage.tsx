import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { listInventory } from '../api/inventory';
import { refreshState } from '../api/state';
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
  const [gateways, setGateways] = useState<GatewayDTO[]>([]);
  const [items, setItems] = useState<DeviceWithGateway[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [expandedRooms, setExpandedRooms] = useState<Set<string>>(
    () => new Set(),
  );

  const load = useCallback(async (silent = false) => {
    if (!silent) {
      setLoading(true);
      setError(null);
    }
    try {
      const inventory = await listInventory();
      setGateways(inventory.gateways);
      const byId = new Map(
        inventory.gateways
          .filter((gateway): gateway is GatewayDTO & { id: string } => !!gateway.id)
          .map((gateway) => [gateway.id, gateway]),
      );
      setItems(
        inventory.devices.flatMap((device) => {
          const gateway = device.gatewayId
            ? byId.get(device.gatewayId)
            : undefined;
          return gateway ? [{ device, gateway }] : [];
        }),
      );
      if (silent) setError(null);
    } catch (err) {
      setError(
        err instanceof ApiError ? err.message : t('errors.loadDevices'),
      );
    } finally {
      if (!silent) setLoading(false);
    }
  }, [t]);

  const syncThenLoad = useCallback(
    async (force: boolean) => {
      try {
        await refreshState(force);
      } catch (err) {
        setError(
          err instanceof ApiError ? err.message : t('errors.loadDevices'),
        );
        return;
      }
      for (let attempt = 0; attempt < 3; attempt++) {
        if (attempt > 0) {
          await new Promise((resolve) => setTimeout(resolve, 500));
        }
        try {
          await load(true);
          return;
        } catch (err) {
          if (attempt === 2) {
            setError(
              err instanceof ApiError ? err.message : t('errors.loadDevices'),
            );
          }
        }
      }
    },
    [load, t],
  );

  useEffect(() => {
    void load();
  }, [load]);

  const pullEnabled = gateways.some((gateway) => gateway.stateUpdatesEnabled);

  useEffect(() => {
    if (!pullEnabled) return undefined;
    const tick = () => {
      if (document.visibilityState === 'visible') {
        void syncThenLoad(false);
      }
    };
    const id = window.setInterval(tick, 10_000);
    document.addEventListener('visibilitychange', tick);
    return () => {
      window.clearInterval(id);
      document.removeEventListener('visibilitychange', tick);
    };
  }, [pullEnabled, syncThenLoad]);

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
                              onAfterCommand={
                                gateway.stateUpdatesEnabled
                                  ? () => {
                                      void syncThenLoad(true);
                                    }
                                  : undefined
                              }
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
