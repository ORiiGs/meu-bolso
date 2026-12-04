import axios from 'axios';

import { clearAuthData, getAuthToken } from './authStorage';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL,
});

// Antes de cada requisição: envia o token do usuário logado.
api.interceptors.request.use((config) => {
  const token = getAuthToken();

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

// Depois de cada resposta: se o token venceu ou é inválido (401),
// limpa o login e volta para a tela de login.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const isAuthRequest = error.config?.url?.startsWith('/auth/');

    if (error.response?.status === 401 && !isAuthRequest) {
      clearAuthData();
      window.location.assign('/login');
    }

    return Promise.reject(error);
  },
);

export function getErrorMessage(error, fallback) {
  if (error.response?.data?.message) {
    return error.response.data.message;
  }

  if (!error.response) {
    return 'Não foi possível conectar ao servidor. Tente novamente mais tarde.';
  }

  return fallback;
}

// Erros de validação por campo, ex.: { name: 'O nome é obrigatório' }
export function getFieldErrors(error) {
  return error.response?.data?.fields || {};
}

export default api;
