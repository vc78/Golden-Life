import {
  ACCESS_TOKEN_KEY,
  AUTH_CHANGED_EVENT,
  AUTH_USER_KEY,
  REFRESH_TOKEN_KEY,
  apiClient,
  clearAuthStorage,
} from '@/services/api/client'

export interface AuthUser {
  userId: number
  fullName: string
  email: string
  mobileNumber: string
  accountStatus: string
  emailVerified: boolean
  mobileVerified: boolean
  sessionId?: number
  roles: string[]
  permissions: string[]
}

interface ApiEnvelope<T> {
  success: boolean
  message: string
  data: T
}

interface LoginResponseData {
  user: AuthUser
  tokens: {
    accessToken: string
    refreshToken: string
    tokenType: string
    expiresInSeconds: number
    sessionId?: number
  }
}

export interface RegisterPayload {
  fullName: string
  email: string
  mobileNumber: string
  password: string
}

export function getStoredUser(): AuthUser | null {
  try {
    const raw = window.localStorage.getItem(AUTH_USER_KEY)
    return raw ? (JSON.parse(raw) as AuthUser) : null
  } catch {
    return null
  }
}

export function isAuthenticated(): boolean {
  try {
    return Boolean(window.localStorage.getItem(ACCESS_TOKEN_KEY))
  } catch {
    return false
  }
}

export const authService = {
  async login(identifier: string, password: string): Promise<AuthUser> {
    const { data } = await apiClient.post<ApiEnvelope<LoginResponseData>>('/api/v1/auth/login', {
      identifier,
      password,
      deviceType: 'DESKTOP',
      loginSource: 'WEBSITE',
    })
    const { user, tokens } = data.data
    window.localStorage.setItem(ACCESS_TOKEN_KEY, tokens.accessToken)
    window.localStorage.setItem(REFRESH_TOKEN_KEY, tokens.refreshToken)
    window.localStorage.setItem(AUTH_USER_KEY, JSON.stringify(user))
    window.dispatchEvent(new Event(AUTH_CHANGED_EVENT))

    // Merge guest cart into authenticated user cart if present
    try {
      await apiClient.post('/api/cart/merge')
    } catch {
      // Ignore merge failures if guest cart was empty
    }
    return user
  },

  async register(payload: RegisterPayload): Promise<{ message: string; user: AuthUser }> {
    const { data } = await apiClient.post<ApiEnvelope<LoginResponseData>>(
      '/api/v1/auth/register',
      payload,
    )
    const { user, tokens } = data.data
    window.localStorage.setItem(ACCESS_TOKEN_KEY, tokens.accessToken)
    window.localStorage.setItem(REFRESH_TOKEN_KEY, tokens.refreshToken)
    window.localStorage.setItem(AUTH_USER_KEY, JSON.stringify(user))
    window.dispatchEvent(new Event(AUTH_CHANGED_EVENT))
    try {
      await apiClient.post('/api/cart/merge')
    } catch {
      // Ignore merge failures if guest cart was empty
    }
    return { message: data.message, user }
  },

  async loginWithGoogle(idToken: string): Promise<AuthUser> {
    const { data } = await apiClient.post<ApiEnvelope<LoginResponseData>>('/api/v1/auth/google', {
      idToken,
    })
    const { user, tokens } = data.data
    window.localStorage.setItem(ACCESS_TOKEN_KEY, tokens.accessToken)
    window.localStorage.setItem(REFRESH_TOKEN_KEY, tokens.refreshToken)
    window.localStorage.setItem(AUTH_USER_KEY, JSON.stringify(user))
    window.dispatchEvent(new Event(AUTH_CHANGED_EVENT))
    try {
      await apiClient.post('/api/cart/merge')
    } catch {
      // Ignore merge failures if guest cart was empty
    }
    return user
  },

  async logout(): Promise<void> {
    try {
      const refreshToken = window.localStorage.getItem(REFRESH_TOKEN_KEY)
      await apiClient.post('/api/v1/auth/logout', refreshToken ? { refreshToken } : {})
    } catch {
      // Clear local session regardless
    } finally {
      clearAuthStorage()
    }
  },

  async getCurrentUser(): Promise<AuthUser | null> {
    if (!isAuthenticated()) return null
    try {
      const { data } = await apiClient.get<ApiEnvelope<AuthUser>>('/api/v1/auth/me')
      window.localStorage.setItem(AUTH_USER_KEY, JSON.stringify(data.data))
      window.dispatchEvent(new Event(AUTH_CHANGED_EVENT))
      return data.data
    } catch {
      return getStoredUser()
    }
  },

  async forgotPassword(identifier: string): Promise<{
    delivered: boolean
    deliveryStatus: string
    message: string
    maskedDestination: string
  }> {
    const { data } = await apiClient.post<
      ApiEnvelope<{
        delivered: boolean
        deliveryStatus: string
        message: string
        maskedDestination: string
      }>
    >('/api/v1/auth/password/forgot', { identifier })
    return data.data
  },

  async verifyResetOtp(identifier: string, otp: string): Promise<string> {
    const { data } = await apiClient.post<ApiEnvelope<{ resetToken?: string; token?: string }>>(
      '/api/v1/auth/otp/verify',
      {
        identifier,
        otp,
        purpose: 'PASSWORD_RESET',
      },
    )
    const resetToken = data.data?.resetToken || data.data?.token
    if (!resetToken) {
      throw new Error('Password reset token was not issued by the server.')
    }
    return resetToken
  },

  async resetPassword(resetToken: string, newPassword: string): Promise<string> {
    const { data } = await apiClient.post<ApiEnvelope<unknown>>('/api/v1/auth/password/reset', {
      resetToken,
      newPassword,
    })
    return data.message
  },

  async changePassword(currentPassword: string, newPassword: string): Promise<string> {
    const { data } = await apiClient.post<ApiEnvelope<unknown>>('/api/v1/auth/password/change', {
      currentPassword,
      newPassword,
    })
    return data.message
  },
}
