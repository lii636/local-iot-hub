const STORAGE_KEY = 'shm.admin.basic';

export type AdminCredentials = {
  username: string;
  password: string;
};

function encodeBasic({ username, password }: AdminCredentials): string {
  const token = `${username}:${password}`;
  return `Basic ${btoa(token)}`;
}

export function getAdminCredentials(): AdminCredentials | null {
  const raw = sessionStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return null;
  }
  try {
    const parsed = JSON.parse(raw) as AdminCredentials;
    if (
      typeof parsed.username === 'string' &&
      parsed.username &&
      typeof parsed.password === 'string' &&
      parsed.password
    ) {
      return parsed;
    }
  } catch {
    // ignore corrupt storage
  }
  sessionStorage.removeItem(STORAGE_KEY);
  return null;
}

export function setAdminCredentials(credentials: AdminCredentials): void {
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(credentials));
}

export function clearAdminCredentials(): void {
  sessionStorage.removeItem(STORAGE_KEY);
}

export function getAdminAuthorizationHeader(): string | null {
  const credentials = getAdminCredentials();
  return credentials ? encodeBasic(credentials) : null;
}

/** Verifies credentials against a protected mutation endpoint (expects 400, not 401). */
export async function verifyAdminCredentials(
  credentials: AdminCredentials,
): Promise<boolean> {
  const response = await fetch('/gateways', {
    method: 'POST',
    headers: {
      Authorization: encodeBasic(credentials),
      'Content-Type': 'application/json',
    },
    body: '{}',
  });
  return response.status !== 401 && response.status !== 403;
}
