import React, { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/services';
import { getStoredTokens, setStoredTokens } from '../api/client';
import type { AuthenticatedUser, LoginResponse } from '../types/api';

interface AuthContextValue {
  user: AuthenticatedUser | null;
  loading: boolean;
  isAdmin: boolean;
  isSuperAdmin: boolean;
  login: (identifier: string, password: string) => Promise<AuthenticatedUser>;
  loginWithGoogle: (idToken: string) => Promise<AuthenticatedUser>;
  loginWithOtp: (mobileNumber: string, otp: string) => Promise<AuthenticatedUser>;
  logout: () => Promise<void>;
  refreshIdentity: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

const ADMIN_ROLES = new Set([
  'SUPER_ADMIN',
  'ORDER_MANAGER',
  'FINANCE_ADMIN',
  'INVENTORY_MANAGER',
  'CUSTOMER_SUPPORT',
  'AUDITOR',
  'SERVICE_COORDINATOR',
]);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthenticatedUser | null>(null);
  const [loading, setLoading] = useState(true);

  const refreshIdentity = async () => {
    const tokens = getStoredTokens();
    if (!tokens?.accessToken) {
      setUser(null);
      setLoading(false);
      return;
    }
    try {
      const me = await authApi.me();
      setUser(me);
    } catch {
      setStoredTokens(null);
      setUser(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    refreshIdentity();
  }, []);

  const handleAuthSuccess = (res: LoginResponse): AuthenticatedUser => {
    setStoredTokens(res.tokens);
    setUser(res.user);
    return res.user;
  };

  const login = async (identifier: string, password: string) => {
    const res = await authApi.login(identifier, password);
    return handleAuthSuccess(res);
  };

  const loginWithGoogle = async (idToken: string) => {
    const res = await authApi.loginWithGoogle(idToken);
    return handleAuthSuccess(res);
  };

  const loginWithOtp = async (mobileNumber: string, otp: string) => {
    const res = await authApi.verifyOtp(mobileNumber, otp, 'LOGIN');
    if (!res.verified || !res.loginSession) {
      throw new Error(res.message || 'OTP verification failed');
    }
    return handleAuthSuccess(res.loginSession);
  };

  const logout = async () => {
    const tokens = getStoredTokens();
    try {
      if (tokens?.accessToken) {
        await authApi.logout(tokens.refreshToken);
      }
    } catch {
      // Clear local session regardless
    } finally {
      setStoredTokens(null);
      setUser(null);
    }
  };

  const isSuperAdmin = Boolean(user?.roles?.includes('SUPER_ADMIN'));
  const isAdmin = Boolean(user?.roles?.some((r) => ADMIN_ROLES.has(r)));

  return (
    <AuthContext.Provider value={{ user, loading, isAdmin, isSuperAdmin, login, loginWithGoogle, loginWithOtp, logout, refreshIdentity }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
