import axios from 'axios';

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('fc_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !String(error.config?.url).includes('/auth/login')) {
      localStorage.removeItem('fc_token');
      localStorage.removeItem('fc_user');
      window.dispatchEvent(new Event('fc:unauthorized'));
    }
    return Promise.reject(error);
  },
);

export function mensagemErro(error: unknown, fallback = 'Não foi possível concluir a operação.') {
  if (axios.isAxiosError(error)) {
    return error.response?.data?.mensagem || error.response?.data?.message || error.response?.data?.detail || fallback;
  }
  return fallback;
}
