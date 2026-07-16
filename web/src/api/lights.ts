import { apiFetch } from './client';
import type { CommandResponse, LightCommandDTO, SwitchAction } from './types';

export function sendLightCommand(
  deviceName: string,
  switchAction: SwitchAction,
  brightness?: number | null,
): Promise<CommandResponse> {
  const body: LightCommandDTO = {
    switchAction,
    brightness: brightness ?? null,
  };

  return apiFetch<CommandResponse>(`/lights/${encodeURIComponent(deviceName)}`, {
    method: 'POST',
    body: JSON.stringify(body),
  });
}
