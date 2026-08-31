import { apiFetch } from './client';

export function refreshState(force = false): Promise<void> {
  const query = force ? '?force=true' : '';
  return apiFetch<void>(`/state/refresh${query}`, {
    method: 'POST',
  });
}
