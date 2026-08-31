import { apiFetch } from './client';
import type { GatewayDTO } from './types';

export function listGateways(): Promise<GatewayDTO[]> {
  return apiFetch<GatewayDTO[]>('/gateways');
}

export function createGateway(
  gateway: Omit<GatewayDTO, 'id'> & { id?: null },
): Promise<GatewayDTO> {
  return apiFetch<GatewayDTO>('/gateways', {
    method: 'POST',
    body: JSON.stringify({ ...gateway, id: null }),
  });
}

export function patchGateway(
  id: string,
  patch: Partial<Pick<GatewayDTO, 'name' | 'ipAddress' | 'protocol' | 'credentials' | 'stateUpdatesEnabled'>>,
): Promise<GatewayDTO> {
  return apiFetch<GatewayDTO>(`/gateways/${id}`, {
    method: 'PATCH',
    body: JSON.stringify(patch),
  });
}
