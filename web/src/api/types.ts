export type DeviceType = 'SIMPLE_LIGHT' | 'DIMMABLE_LIGHT';
export type DeviceState = 'ON' | 'OFF' | 'UNKNOWN';
export type SwitchAction = 'TURN_ON' | 'TURN_OFF';
export type Protocol = 'MEGA_D';

export interface GatewayDTO {
  id: string | null;
  name: string;
  ipAddress: string;
  protocol: Protocol;
  stateUpdatesEnabled: boolean;
  credentialsConfigured: boolean;
}

export interface GatewayWriteDTO {
  id?: string | null;
  name: string;
  ipAddress: string;
  protocol: Protocol;
  credentials: string;
  stateUpdatesEnabled?: boolean | null;
}

export interface DeviceDTO {
  id: string | null;
  gatewayId: string | null;
  type: DeviceType;
  name: string;
  port: number;
  room: string | null;
  state: DeviceState | null;
  level?: number | null;
  lastNonZeroLevel?: number | null;
}

export interface InventoryDTO {
  gateways: GatewayDTO[];
  devices: DeviceDTO[];
}

export interface DeviceWriteDTO {
  id?: string | null;
  type: DeviceType;
  name: string;
  port: number;
  room?: string | null;
}

export interface DevicePatchDTO {
  type?: DeviceType | null;
  name?: string | null;
  port?: number | null;
  room?: string | null;
}


export interface LightCommandDTO {
  switchAction: SwitchAction;
  brightness?: number | null;
}

export interface CommandResponseDTO {
  statusCode: number;
  body: string;
}

export interface ErrorResponseDTO {
  code: string;
  message: string;
  timestamp: string;
}
