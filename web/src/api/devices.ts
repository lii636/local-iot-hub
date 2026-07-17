import { apiFetch } from './client';
import type { DeviceDTO } from './types';

export function listDevices(gatewayId: string): Promise<DeviceDTO[]> {
  return apiFetch<DeviceDTO[]>(`/gateways/${gatewayId}/devices`);
}

export function createDevice(
  gatewayId: string,
  device: Pick<DeviceDTO, 'type' | 'name' | 'port' | 'room'>,
): Promise<DeviceDTO> {
  return apiFetch<DeviceDTO>(`/gateways/${gatewayId}/devices`, {
    method: 'POST',
    body: JSON.stringify({
      id: null,
      gatewayId: null,
      state: null,
      ...device,
      room: device.room?.trim() ? device.room.trim() : null,
    }),
  });
}

export function updateDevice(
  gatewayId: string,
  deviceId: string,
  device: Pick<DeviceDTO, 'type' | 'name' | 'port' | 'room'>,
): Promise<DeviceDTO> {
  return apiFetch<DeviceDTO>(`/gateways/${gatewayId}/devices/${deviceId}`, {
    method: 'PUT',
    body: JSON.stringify({
      id: null,
      gatewayId: null,
      state: null,
      ...device,
      room: device.room?.trim() ? device.room.trim() : null,
    }),
  });
}

export function deleteDevice(
  gatewayId: string,
  deviceId: string,
): Promise<void> {
  return apiFetch<void>(`/gateways/${gatewayId}/devices/${deviceId}`, {
    method: 'DELETE',
  });
}
