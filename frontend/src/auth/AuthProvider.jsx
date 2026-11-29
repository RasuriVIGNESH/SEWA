import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { login as loginRequest } from '../services/authApi';

const AuthContext = createContext(null);
const TOKEN_KEY = 'sewa_access_token';

export function AuthProvider({ children }) {
  const queryClient = useQueryClient();
  const [token, setToken] = useState(() => sessionStorage.getItem(TOKEN_KEY));

  const logout = useCallback(() => {
    sessionStorage.removeItem(TOKEN_KEY);
    setToken(null);
    queryClient.clear();
  }, [queryClient]);

  useEffect(() => {
    const onUnauthorized = () => logout();
    window.addEventListener('sewa:unauthorized', onUnauthorized);
    return () => window.removeEventListener('sewa:unauthorized', onUnauthorized);
  }, [logout]);

  const signIn = useCallback(async (credentials) => {
    const response = await loginRequest(credentials);
    if (!response?.token) throw new Error('The backend login response did not include a token.');
    sessionStorage.setItem(TOKEN_KEY, response.token);
    setToken(response.token);
    return response;
  }, []);

  const value = useMemo(() => ({ token, isAuthenticated: Boolean(token), signIn, logout }), [token, signIn, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth must be used inside AuthProvider.');
  return value;
}
