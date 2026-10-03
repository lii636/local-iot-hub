import { webLogger } from '../lib/logger';
import { getAdminAuthorizationHeader } from './adminAuth';
import type { ErrorResponseDTO } from './types';

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly status: number,
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

async function parseError(response: Response): Promise<string> {
  try {
    const data = (await response.json()) as ErrorResponseDTO;
    return data.message || response.statusText;
  } catch {
    return response.statusText || `Request failed (${response.status})`;
  }
}

export async function apiFetch<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const method = (options.method ?? 'GET').toUpperCase();
  const headers = new Headers(options.headers);
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (!headers.has('Authorization')) {
    const authorization = getAdminAuthorizationHeader();
    if (authorization) {
      headers.set('Authorization', authorization);
    }
  }

  try {
    const response = await fetch(path, { ...options, headers });

    if (response.status === 204 || response.status === 202) {
      webLogger.debug('API request completed', { method, path, status: response.status });
      return undefined as T;
    }

    if (!response.ok) {
      const message = await parseError(response);
      webLogger.warn('API request failed', { method, path, status: response.status, message });
      throw new ApiError(message, response.status);
    }

    const text = await response.text();
    webLogger.debug('API request completed', { method, path, status: response.status });
    if (!text) {
      return undefined as T;
    }

    return JSON.parse(text) as T;
  } catch (error) {
    if (error instanceof ApiError) {
      throw error;
    }
    webLogger.error('API request transport error', {
      method,
      path,
      message: error instanceof Error ? error.message : String(error),
    });
    throw error;
  }
}
