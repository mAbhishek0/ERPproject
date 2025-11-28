// src/api/apiClient.js
import axios from "axios";
import { STORAGE, API_BASE_URL } from "../constants";
import { clearAuth } from "../auth/AuthContext";
import { enhanceError } from "../utils/errors";

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  timeout: 10000, // 10 seconds
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  }
});

// Request queue for token refresh
let isRefreshing = false;
let failedQueue = [];

const processQueue = (error, token = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

/**
 * Request interceptor to add auth token to requests
 */
apiClient.interceptors.request.use(
  (config) => {
    // Skip adding auth header for token refresh and login endpoints
    const skipAuth = [
      '/auth/refresh',
      '/auth/login',
      '/auth/google'
    ].some(path => config.url.endsWith(path));

    if (!skipAuth) {
      const token = localStorage.getItem(STORAGE.TOKEN);
      // Do not send Authorization header for cookie-session sentinel
      if (token && token !== 'session') {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    
    // Add request timestamp for debugging
    config.metadata = { startTime: new Date() };
    
    return config;
  },
  (error) => {
    // Handle request creation errors
    const enhancedError = enhanceError(error, {
      defaultMessage: "Failed to create request"
    });
    return Promise.reject(enhancedError);
  }
);

/**
 * Response interceptor to handle common errors and token refresh
 */
apiClient.interceptors.response.use(
  (response) => {
    // Log successful request duration
    if (response.config.metadata?.startTime) {
      const endTime = new Date();
      const duration = endTime - response.config.metadata.startTime;
      console.debug(`[API] ${response.config.method?.toUpperCase()} ${response.config.url} - ${response.status} (${duration}ms)`);
    }
    
    // Handle success responses that might contain error information
    if (response.data?.success === false) {
      const error = new Error(response.data.message || "Request failed");
      error.response = response;
      return Promise.reject(error);
    }
    
    return response;
  },
  async (error) => {
    const originalRequest = error.config;
    const currentToken = localStorage.getItem(STORAGE.TOKEN);
    const isSessionMode = currentToken === 'session';
    
    // Log error details
    if (originalRequest?.metadata?.startTime) {
      const endTime = new Date();
      const duration = endTime - originalRequest.metadata.startTime;
      console.error(
        `[API Error] ${originalRequest.method?.toUpperCase()} ${originalRequest.url} - ` +
        `${error.response?.status || 'No Response'} (${duration}ms)`,
        error
      );
    }

    // Skip refresh logic if no response (network error) or already retried
    if (!error.response || originalRequest._retry) {
      return Promise.reject(enhanceError(error));
    }

    const { status } = error.response;
    const hadLocalJwt = !!localStorage.getItem(STORAGE.TOKEN);

    // Handle 401 Unauthorized (token refresh)
    if (status === 401 && hadLocalJwt && !originalRequest._retry) {
      if (isRefreshing) {
        // Queue the request to be retried after token refresh
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        })
        .then(token => {
          if (originalRequest._sessionMode) {
            if (originalRequest.headers) {
              delete originalRequest.headers.Authorization;
            }
          } else if (token) {
            originalRequest.headers.Authorization = `Bearer ${token}`;
          }
          return apiClient(originalRequest);
        })
        .catch(err => Promise.reject(enhanceError(err)));
      }

      originalRequest._retry = true;
      originalRequest._sessionMode = isSessionMode;
      isRefreshing = true;

      try {
        // Attempt to refresh the token
        const response = await axios.post(
          `${API_BASE_URL}/auth/refresh`,
          {} ,
          { 
            withCredentials: true
          }
        );

        const { access_token } = response.data;
        
        // Cookie-session mode: keep sentinel, do NOT attach Authorization header
        if (isSessionMode) {
          processQueue(null, null);
          if (originalRequest.headers) {
            delete originalRequest.headers.Authorization;
          }
          return apiClient(originalRequest);
        }

        // JWT mode: update stored token and retry original request
        if (access_token) {
          localStorage.setItem(STORAGE.TOKEN, access_token);
          originalRequest.headers.Authorization = `Bearer ${access_token}`;
          processQueue(null, access_token);
          return apiClient(originalRequest);
        }

        throw new Error("No access token in refresh response");
        
      } catch (refreshError) {
        // Clear auth and notify app of logout
        processQueue(refreshError, null);
        clearAuth();
        window.dispatchEvent(new Event("auth:unauthorized"));
        
        const enhancedError = enhanceError(refreshError, {
          defaultMessage: "Session expired. Please log in again.",
          includeOriginal: true
        });
        
        return Promise.reject(enhancedError);
        
      } finally {
        isRefreshing = false;
      }
    }
    
    // Handle other error statuses
    const enhancedError = enhanceError(error);
    
    // Auto-logout on 401/403 if we have a token
    if ((status === 401 || status === 403) && hadLocalJwt) {
      clearAuth();
      window.dispatchEvent(new Event("auth:unauthorized"));
    }
    
    return Promise.reject(enhancedError);
  }
);

// Add a helper method for common API patterns
apiClient.safeGet = async (url, config = {}) => {
  try {
    const response = await apiClient.get(url, config);
    return { data: response.data, error: null };
  } catch (error) {
    return { data: null, error: enhanceError(error) };
  }
};

// Add a method to detect canceled requests
apiClient.isCancel = axios.isCancel;

export default apiClient;
