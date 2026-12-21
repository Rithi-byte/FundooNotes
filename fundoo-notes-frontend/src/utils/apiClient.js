import axios from 'axios';
import { clearAuth, getToken } from './token';

// One axios object for every backend call, so the URL and headers are set in one place
const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Adds the token to every request
apiClient.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Token missing, expired or logged out: go back to the login page
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const url = error.config?.url || '';
    if (error.response?.status === 401 && !url.includes('/api/users/login') && getToken()) {
      clearAuth();
      window.location.assign('/login');
    }
    return Promise.reject(error);
  }
);

// Readable message from a failed request
export const errorMessage = (error, fallback = 'Something went wrong') => {
  const data = error.response?.data;
  if (data?.errors?.length) {
    return data.errors.join('. ');
  }
  if (data?.message) {
    return data.message;
  }
  if (!error.response) {
    return 'Cannot reach the server. Is the backend running?';
  }
  return fallback;
};

export default apiClient;
