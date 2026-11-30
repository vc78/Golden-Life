import type { ApiErrorResponse, ApiResponse, TokenResponse } from '../types/api';

const BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/+$/, '');
const STORAGE_KEY = 'gl_auth_tokens';

export class ApiClientError extends Error {
  status: number;
  errorCode?: string;
  validationErrors?: Record<string, string>;

  constructor(status: number, message: string, errorCode?: string, validationErrors?: Record<string, string>) {
    super(message);
    this.status = status;
    this.errorCode = errorCode;
    this.validationErrors = validationErrors;
  }
}

export function getStoredTokens(): TokenResponse | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as TokenResponse) : null;
  } catch {
    return null;
  }
}

export function setStoredTokens(tokens: TokenResponse | null): void {
  if (!tokens) {
    localStorage.removeItem(STORAGE_KEY);
    return;
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(tokens));
}

let refreshPromise: Promise<TokenResponse | null> | null = null;

async function refreshAccessToken(): Promise<TokenResponse | null> {
  if (refreshPromise) return refreshPromise;
  const current = getStoredTokens();
  if (!current?.refreshToken) return null;

  refreshPromise = (async () => {
    try {
      const res = await fetch(`${BASE_URL}/api/v1/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken: current.refreshToken }),
      });
      if (!res.ok) {
        setStoredTokens(null);
        return null;
      }
      const body = (await res.json()) as ApiResponse<TokenResponse>;
      if (body.success && body.data) {
        setStoredTokens(body.data);
        return body.data;
      }
      setStoredTokens(null);
      return null;
    } catch {
      return null;
    } finally {
      refreshPromise = null;
    }
  })();

  return refreshPromise;
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {},
  retryOnUnauthorized = true
): Promise<T> {
  const tokens = getStoredTokens();
  const headers = new Headers(options.headers || {});
  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json');
  }
  if (tokens?.accessToken) {
    headers.set('Authorization', `Bearer ${tokens.accessToken}`);
  }

  const res = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers,
  });

  if (res.status === 401 && retryOnUnauthorized && tokens?.refreshToken) {
    const renewed = await refreshAccessToken();
    if (renewed?.accessToken) {
      return apiRequest<T>(path, options, false);
    }
  }

  if (res.status === 204) {
    return undefined as T;
  }

  const text = await res.text();
  let parsed: unknown = null;
  try {
    parsed = text ? JSON.parse(text) : null;
  } catch {
    parsed = null;
  }

  if (!res.ok) {
    const err = parsed as ApiErrorResponse | null;
    throw new ApiClientError(
      res.status,
      err?.message || `Request failed with status ${res.status}`,
      err?.errorCode,
      err?.validationErrors
    );
  }

  const envelope = parsed as ApiResponse<T>;
  return envelope && typeof envelope === 'object' && 'data' in envelope ? envelope.data : (parsed as T);
}
