import React, { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/auth';
import { userApi } from '../api/user';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const token = localStorage.getItem('token');
  const isAuthenticated = typeof token === 'string' && token.split('.').length === 3;

  useEffect(() => {
    const bootstrap = async () => {
      try {
        const t = localStorage.getItem('token');
        const looksLikeJwt = typeof t === 'string' && t.split('.').length === 3;
        if (!looksLikeJwt) {
          if (t) localStorage.removeItem('token');
          setUser(null);
          return;
        }
        const res = await userApi.getProfile();
        setUser(res.data || null);
      } catch (_) {
        localStorage.removeItem('token');
        setUser(null);
      } finally {
        setLoading(false);
      }
    };
    bootstrap();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const login = async (email, password) => {
    const res = await authApi.login({ email, password });
    const token = res?.data?.token || res?.data;
    if (token) localStorage.setItem('token', token);
    const profile = await userApi.getProfile();
    setUser(profile.data || null);
  };

  const logout = () => {
    localStorage.removeItem('token');
    setUser(null);
  };

  const value = useMemo(
    () => ({ user, setUser, loading, isAuthenticated, login, logout }),
    [user, loading, isAuthenticated]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => useContext(AuthContext);

