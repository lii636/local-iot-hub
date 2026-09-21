import { apiFetch } from './client';
import type { CommandResponseDTO, LightCommandDTO, SwitchAction } from './types';

export function sendLightCommand(
  gatewayId: string,
  deviceId: string,
  switchAction: SwitchAction,
  brightness?: number | null,
): Promise<CommandResponseDTO> {
  const body: LightCommandDTO = {
    switchAction,
    brightness: brightness ?? null,
  };

  return apiFetch<CommandResponseDTO>(
    `/gateways/${gatewayId}/devices/lights/${deviceId}`,
    {
      method: 'POST',
      body: JSON.stringify(body),
    },
  );
}
