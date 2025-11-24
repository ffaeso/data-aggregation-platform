import type {AxiosRequestConfig} from 'axios';

import axios from 'axios';

import {CONFIG} from "../global-config";

// ----------------------------------------------------------------------

const axiosInstance = axios.create({
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true, // Enable sending/receiving cookies for session-based auth
});

// Mock axios instance for template demo endpoints (no credentials to avoid CORS issues)
const mockAxios = axios.create({
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * Optional: Add token (if using auth)
 *
 axiosInstance.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
*
*/

axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    let message = 'Something went wrong!';

    if (error.response?.data) {
      const data = error.response.data;

      // Handle ErrorResponseDto format (404, 409, 500)
      if (data.errorMessage) {
        message = data.errorMessage;
      } else if (data.message) {
        message = data.message;
      }
      // Handle validation errors format (400) - Map<String, String>
      else if (typeof data === 'object' && !Array.isArray(data)) {
        const errors = Object.entries(data)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join(', ');
        message = errors || 'Validation failed';
      }
      // Fallback to error message or status text
      else {
        message = error.message || error.response.statusText || 'Something went wrong!';
      }
    } else if (error.message) {
      message = error.message;
    }

    console.error('Axios error:', message);
    return Promise.reject(new Error(message));
  }
);

mockAxios.interceptors.response.use(
  (response) => response,
  (error) => {
    let message = 'Something went wrong!';

    if (error.response?.data) {
      const data = error.response.data;

      // Handle ErrorResponseDto format (404, 409, 500)
      if (data.errorMessage) {
        message = data.errorMessage;
      } else if (data.message) {
        message = data.message;
      }
      // Handle validation errors format (400) - Map<String, String>
      else if (typeof data === 'object' && !Array.isArray(data)) {
        const errors = Object.entries(data)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join(', ');
        message = errors || 'Validation failed';
      }
      // Fallback to error message or status text
      else {
        message = error.message || error.response.statusText || 'Something went wrong!';
      }
    } else if (error.message) {
      message = error.message;
    }

    console.error('Mock API error:', message);
    return Promise.reject(new Error(message));
  }
);

export default axiosInstance;
export {mockAxios};

// ----------------------------------------------------------------------

export const fetcher = async <T = unknown>(
  args: string | [string, AxiosRequestConfig]
): Promise<T> => {
  try {
    const [url, config] = Array.isArray(args) ? args : [args, {}];

    // Use mockAxios for demo API endpoints (absolute URLs), axiosInstance for local endpoints
    const instance = url.startsWith('http') ? mockAxios : axiosInstance;
    const res = await instance.get<T>(url, config);

    return res.data;
  } catch (error) {
    console.error('Fetcher failed:', error);
    throw error;
  }
};

// ----------------------------------------------------------------------

export const endpoints = {
  auth: {
    me: '/api/users/me',
    signIn: '/api/auth/login',
    signOut: '/api/auth/logout',
  },
  events: {
    list: '/api/events',
    details: (id: string) => `/api/events/${id}`,
    delete: (id: string) => `/api/events/${id}`,
    checkName: '/api/events/check-name',
    gaMetrics: (id: string) => `/api/events/${id}/ga-metrics`,
    metaMetrics: (id: string) => `/api/events/${id}/meta-metrics`,
  },
  suggestions: {
    pagePaths: '/api/suggestions/page-paths',
    campaignNames: '/api/suggestions/campaign-names',
  },
  // Template demo endpoints - kept for reference but not used in production
  chat: `${CONFIG.serverUrl}/api/chat`,
  kanban: `${CONFIG.serverUrl}/api/kanban`,
  calendar: `${CONFIG.serverUrl}/api/calendar`,
  mail: {
    list: `${CONFIG.serverUrl}/api/mail/list`,
    details: `${CONFIG.serverUrl}/api/mail/details`,
    labels: `${CONFIG.serverUrl}/api/mail/labels`,
  },
  post: {
    list: `${CONFIG.serverUrl}/api/post/list`,
    details: `${CONFIG.serverUrl}/api/post/details`,
    latest: `${CONFIG.serverUrl}/api/post/latest`,
    search: `${CONFIG.serverUrl}/api/post/search`,
  },
  product: {
    list: `${CONFIG.serverUrl}/api/product/list`,
    details: `${CONFIG.serverUrl}/api/product/details`,
    search: `${CONFIG.serverUrl}/api/product/search`,
  },
} as const;
