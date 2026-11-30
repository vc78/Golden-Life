/**
 * Centralized runtime environment configuration.
 * Only public Vite environment variables are exposed here.
 */
export const env = {
  apiBaseUrl: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
} as const
