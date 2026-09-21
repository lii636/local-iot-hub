import { apiFetch } from './client';
import type { GatewayDTO, GatewayWriteDTO } from './types';

export function listGateways(): Promise<GatewayDTO[]> {
  return apiFetch<GatewayDTO[]>('/gateways');
}

export function createGateway(
  gateway: Omit<GatewayWriteDTO, 'id'> & { id?: null },
): Promise<GatewayDTO> {
  return apiFetch<GatewayDTO>('/gateways', {
    method: 'POST',
    body: JSON.stringify({ ...gateway, id: null }),
  });
}

export function patchGateway(
  id: string,
  patch: Partial<
    Pick<
      GatewayWriteDTO,
      'name' | 'ipAddress' | 'protocol' | 'credentials' | 'stateUpdatesEnabled'
    >
  >,
): Promise<GatewayDTO> {
  return apiFetch<GatewayDTO>(`/gateways/${id}`, {
    method: 'PATCH',
    body: JSON.stringify(patch),
  });
}
