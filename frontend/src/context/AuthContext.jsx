import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/authApi';
import { tokens } from '../api/client';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export const ROLE_HOME = { CUSTOMER: '/customer', STAFF: '/staff', DRIVER: '/driver', FLEET_MANAGER: '/fleet', ADMIN: '/admin' };

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(!!tokens.access);

  const refreshUser = useCallback(async () => { setUser(await authApi.me()); }, []);

  useEffect(() => {
    if (!tokens.access) return;
    authApi.me().then(setUser).catch(() => tokens.clear()).finally(() => setLoading(false));
  }, []);

  const store = (res) => { tokens.set(res.accessToken, res.refreshToken); setUser(res.user); return res.user; };
  const login = async (email, password) => store(await authApi.login({ email, password }));
  const register = async (body) => store(await authApi.register(body));
  const logout = async () => {
    try { await authApi.logout(); } catch (e) { /* token may already be invalid */ }   // server-side invalidation
    tokens.clear(); setUser(null);
  };
  const hasRole = (...roles) => !!user && roles.includes(user.role);

  return <AuthContext.Provider value={{ user, loading, login, register, logout, refreshUser, hasRole }}>{children}</AuthContext.Provider>;
}
