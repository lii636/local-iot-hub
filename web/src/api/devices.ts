import { apiFetch } from './client';
import type { DeviceDTO, DeviceWriteDTO } from './types';

export function listDevices(gatewayId: string): Promise<DeviceDTO[]> {
  return apiFetch<DeviceDTO[]>(`/gateways/${gatewayId}/devices`);
}

export function createDevice(
  gatewayId: string,
  device: Omit<DeviceWriteDTO, 'id'> & { id?: null },
): Promise<DeviceDTO> {
  return apiFetch<DeviceDTO>(`/gateways/${gatewayId}/devices`, {
    method: 'POST',
    body: JSON.stringify({
      ...device,
      id: null,
      room: device.room?.trim() ? device.room.trim() : null,
    }),
  });
}

export function updateDevice(
  gatewayId: string,
  deviceId: string,
  device: Omit<DeviceWriteDTO, 'id'> & { id?: null },
): Promise<DeviceDTO> {
  return apiFetch<DeviceDTO>(`/gateways/${gatewayId}/devices/${deviceId}`, {
    method: 'PUT',
    body: JSON.stringify({
      ...device,
      id: null,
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
