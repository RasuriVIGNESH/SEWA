import { apiRequest } from './httpClient';

export const login = (request) => apiRequest('/auth/login', { method: 'POST', body: JSON.stringify(request) });
