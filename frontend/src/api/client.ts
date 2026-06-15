import axios from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL;

if (!baseURL) {
  console.warn(
    'WARNING: VITE_API_BASE_URL is not defined in the environment. API calls will fail. Please check your .env configuration.'
  );
}

export const apiClient = axios.create({
  baseURL: baseURL || '',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Response interceptor to catch global HTTP errors and wrap them nicely
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    let message = 'An unexpected network error occurred.';
    if (error.response) {
      // Server responded with non-2xx code
      message = error.response.data?.message || `Server returned error status ${error.response.status}`;
    } else if (error.request) {
      // Request was made but no response received
      message = 'Failed to connect to the backend monitoring service. Please check your connection.';
    }
    return Promise.reject(new Error(message));
  }
);
