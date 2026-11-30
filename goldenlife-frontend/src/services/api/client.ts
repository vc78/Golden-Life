import axios, { AxiosError, type AxiosInstance, type InternalAxiosRequestConfig } from 'axios'
import { env } from '@/config/env'

export interface ApiError {
  status: number | null
  message: string
  details?: unknown
}

export const ACCESS_TOKEN_KEY = 'goldenlife_access_token'
export const REFRESH_TOKEN_KEY = 'goldenlife_refresh_token'
export const AUTH_USER_KEY = 'goldenlife_auth_user'
export const GUEST_TOKEN_KEY = 'goldenlife_guest_token'
export const AUTH_CHANGED_EVENT = 'goldenlife:auth-changed'

export function getOrCreateGuestToken(): string {
  try {
    let token = window.localStorage.getItem(GUEST_TOKEN_KEY)
    if (!token) {
      token =
        typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function'
          ? crypto.randomUUID()
          : `guest-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`
      window.localStorage.setItem(GUEST_TOKEN_KEY, token)
    }
    return token
  } catch {
    return 'guest-default'
  }
}

export function clearAuthStorage() {
  try {
    window.localStorage.removeItem(ACCESS_TOKEN_KEY)
    window.localStorage.removeItem(REFRESH_TOKEN_KEY)
    window.localStorage.removeItem(AUTH_USER_KEY)
    window.dispatchEvent(new Event(AUTH_CHANGED_EVENT))
  } catch {
    // Ignore storage errors
  }
}

/**
 * Centralized Axios client for the Golden Life Spring Boot backend.
 * Automatically attaches JWT Bearer tokens, guest cart tokens, and handles 401 token refresh.
 */
export const apiClient: AxiosInstance = axios.create({
  baseURL: env.apiBaseUrl,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
  },
})

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  try {
    const accessToken = window.localStorage.getItem(ACCESS_TOKEN_KEY)
    if (accessToken && config.headers) {
      config.headers.Authorization = `Bearer ${accessToken}`
    }
    if (config.headers) {
      config.headers['X-Guest-Token'] = getOrCreateGuestToken()
    }
  } catch {
    // Ignore storage errors
  }
  return config
})

let refreshPromise: Promise<string | null> | null = null

async function tryRefreshAccessToken(): Promise<string | null> {
  try {
    const refreshToken = window.localStorage.getItem(REFRESH_TOKEN_KEY)
    if (!refreshToken) return null
    const { data } = await axios.post<{
      data?: { accessToken?: string; refreshToken?: string }
    }>(`${env.apiBaseUrl}/api/v1/auth/refresh`, { refreshToken })
    const newAccess = data?.data?.accessToken
    const newRefresh = data?.data?.refreshToken
    if (newAccess) {
      window.localStorage.setItem(ACCESS_TOKEN_KEY, newAccess)
      if (newRefresh) {
        window.localStorage.setItem(REFRESH_TOKEN_KEY, newRefresh)
      }
      return newAccess
    }
  } catch {
    clearAuthStorage()
  }
  return null
}

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<{ message?: string }>) => {
    const originalRequest = error.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined
    if (error.response?.status === 401 && originalRequest && !originalRequest._retry) {
      originalRequest._retry = true
      if (!refreshPromise) {
        refreshPromise = tryRefreshAccessToken().finally(() => {
          refreshPromise = null
        })
      }
      const nextToken = await refreshPromise
      if (nextToken && originalRequest.headers) {
        originalRequest.headers.Authorization = `Bearer ${nextToken}`
        return apiClient(originalRequest)
      }
    }

    const normalizedError: ApiError = {
      status: error.response?.status ?? null,
      message:
        error.response?.data?.message ||
        error.message ||
        'An unexpected network error occurred.',
      details: error.response?.data,
    }
    return Promise.reject(normalizedError)
  },
)
