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
