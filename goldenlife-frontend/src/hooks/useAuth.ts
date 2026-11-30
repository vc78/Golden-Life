import { useEffect, useState } from 'react'
import { AUTH_CHANGED_EVENT } from '@/services/api/client'
import { authService, getStoredUser, isAuthenticated, type AuthUser } from '@/services/auth/authService'

export function useAuth() {
  const [user, setUser] = useState<AuthUser | null>(() => getStoredUser())
  const [authenticated, setAuthenticated] = useState<boolean>(() => isAuthenticated())

  useEffect(() => {
    const sync = () => {
      setUser(getStoredUser())
      setAuthenticated(isAuthenticated())
    }
    window.addEventListener(AUTH_CHANGED_EVENT, sync)
    window.addEventListener('storage', sync)
    return () => {
      window.removeEventListener(AUTH_CHANGED_EVENT, sync)
      window.removeEventListener('storage', sync)
    }
  }, [])

  const isAdmin = Boolean(
    user?.roles?.some((r) => r === 'ADMIN' || r === 'SUPER_ADMIN'),
  )

  return {
    user,
    authenticated,
    isAdmin,
    login: authService.login,
    register: authService.register,
    logout: authService.logout,
  }
}
