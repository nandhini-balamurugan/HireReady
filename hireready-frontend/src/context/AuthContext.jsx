import React, { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/authApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('hireready_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('hireready_token'));
  const [loading, setLoading] = useState(!!localStorage.getItem('hireready_token'));

  useEffect(() => {
    const verify = async () => {
      if (!token) {
        setLoading(false);
        return;
      }
      try {
        const res = await authApi.me();
        setUser(res.data);
        localStorage.setItem('hireready_user', JSON.stringify(res.data));
      } catch {
        logout();
      } finally {
        setLoading(false);
      }
    };
    verify();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const persistSession = (authData) => {
    localStorage.setItem('hireready_token', authData.accessToken);
    localStorage.setItem('hireready_user', JSON.stringify(authData.user));
    setToken(authData.accessToken);
    setUser(authData.user);
    return authData.user;
  };

  const login = async (email, password) => {
    const res = await authApi.login({ email, password });
    return persistSession(res.data);
  };

  const registerStudent = async (payload) => {
    const res = await authApi.registerStudent(payload);
    return persistSession(res.data);
  };

  const registerRecruiter = async (payload) => {
    const res = await authApi.registerRecruiter(payload);
    return persistSession(res.data);
  };

  const logout = () => {
    localStorage.removeItem('hireready_token');
    localStorage.removeItem('hireready_user');
    setToken(null);
    setUser(null);
  };

  const dashboardPathFor = (role) => {
    if (role === 'STUDENT') return '/student/dashboard';
    if (role === 'RECRUITER') return '/recruiter/dashboard';
    if (role === 'ADMIN') return '/admin/dashboard';
    return '/';
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        isAuthenticated: !!user && !!token,
        login,
        registerStudent,
        registerRecruiter,
        logout,
        dashboardPathFor,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
};
