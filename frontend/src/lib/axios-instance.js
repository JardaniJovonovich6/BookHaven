import axios from 'axios';
import { AUTH_TOKEN_KEY, getStorageItem, removeStorageItem, setStorageItem } from './storage-manager';

const axiosInstance = axios.create({
  baseURL: import.meta.env.DEV
    ? '/api/v1'
    : import.meta.env.VITE_SERVER_BASE_URL || '/api/v1',
  withCredentials: true,
});
const authRoute = (url) => url?.startsWith('/auth/');
let refreshRequest;

axiosInstance.interceptors.request.use((request) => {
  const token = getStorageItem(AUTH_TOKEN_KEY);
  if (token && !authRoute(request.url)) request.headers.set('Authorization', `Bearer ${token}`);
  request.sessionToken = token;
  return request;
});

axiosInstance.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    if (axios.isCancel(error)) throw error;
    const { config, response } = error;
    if (response?.status === 401 && config && !authRoute(config.url) && !config.retried && !config.skipTokenRefresh) {
      if (config.signal?.aborted) throw error;
      config.retried = true;
      const storedToken = getStorageItem(AUTH_TOKEN_KEY);
      if (storedToken && storedToken !== config.sessionToken) return axiosInstance(config);
      refreshRequest ??= axiosInstance.post('/auth/refresh').then(({ data }) => {
        if (getStorageItem(AUTH_TOKEN_KEY) === storedToken) {
          setStorageItem(AUTH_TOKEN_KEY, data.accessToken);
        }
      }).catch((failure) => {
        if (getStorageItem(AUTH_TOKEN_KEY) === storedToken) removeStorageItem(AUTH_TOKEN_KEY);
        throw failure;
      }).finally(() => { refreshRequest = null; });
      await refreshRequest;
      return axiosInstance(config);
    }
    const apiError = response?.data?.error;
    throw {
      status: apiError?.status ?? response?.status,
      message: apiError?.message ?? (response ? 'The request could not be completed.' : 'Could not reach BookHaven. Please try again.'),
    };
  }
);

export default axiosInstance;
