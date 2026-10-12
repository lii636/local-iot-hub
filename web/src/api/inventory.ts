import { apiFetch } from './client';
import type { InventoryDTO } from './types';

export function listInventory(): Promise<InventoryDTO> {
  return apiFetch<InventoryDTO>('/inventory');
}
