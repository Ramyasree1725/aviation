import axios from 'axios';

const api = axios.create({ baseURL: '/api/v1' });

api.interceptors.request.use((cfg) => {
  const token = localStorage.getItem('aero_token');
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && !err.config.url?.includes('/auth/login')) {
      localStorage.removeItem('aero_token');
      localStorage.removeItem('aero_user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

export default api;
