import React, { createContext, useContext, useState } from 'react';
import { api } from '../api/client';
import { LoginResult, UserSummary } from '../types/erp';

interface AuthContextType {
  user: UserSummary | null;
  login: (username: string, password: string, mfaCode?: string) => Promise<void>;
  logout: () => Promise<void>;
  refreshProfile: () => Promise<void>;
  hasPermission: (perm: string) => boolean;
  hasRole: (role: string) => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserSummary | null>(() => {
    const raw = localStorage.getItem('ff_user');
    return raw ? JSON.parse(raw) : null;
  });

  const login = async (username: string, password: string, mfaCode?: string) => {
    const res = await api.post<{ data: LoginResult }>('/auth/login', { username, password, mfaCode });
    const data = res.data.data;
    localStorage.setItem('ff_access_token', data.accessToken);
    localStorage.setItem('ff_refresh_token', data.refreshToken);
    localStorage.setItem('ff_user', JSON.stringify(data.user));
    setUser(data.user);
  };

  const logout = async () => {
    try {
      await api.post('/auth/logout');
    } catch {
      // ignore
    }
    localStorage.removeItem('ff_access_token');
    localStorage.removeItem('ff_refresh_token');
    localStorage.removeItem('ff_user');
    setUser(null);
  };

  const refreshProfile = async () => {
    const res = await api.get<{ data: UserSummary }>('/auth/me');
    localStorage.setItem('ff_user', JSON.stringify(res.data.data));
    setUser(res.data.data);
  };

  const hasPermission = (perm: string) => {
    if (!user) return false;
    return user.permissions.includes(perm) || user.roles.includes('SYSTEM_ADMIN');
  };

  const hasRole = (role: string) => {
    if (!user) return false;
    return user.roles.includes(role);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, refreshProfile, hasPermission, hasRole }}>
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
