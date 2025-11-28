/**
 * Enhanced error handling utility that provides user-friendly error messages
 * and consistent error objects.
 * 
 * @param {Error|Object} error - The error object from axios or other sources
 * @param {Object} options - Options for error handling
 * @param {string} options.defaultMessage - Default message if none can be extracted
 * @param {boolean} options.includeOriginal - Whether to include original error in response
 * @returns {Object} Enhanced error object with user-friendly message and details
 */
export const enhanceError = (error, {
  defaultMessage = "Something went wrong. Please try again.",
  includeOriginal = false
} = {}) => {
  if (!error) {
    return {
      message: defaultMessage,
      isUserFriendly: true,
      ...(includeOriginal && { originalError: error })
    };
  }

  // Handle axios response errors
  if (error.response) {
    const { status, data } = error.response;
    
    // Common error formats from backend
    const serverMessage = data?.message || data?.error || data?.error_description;
    
    switch (status) {
      case 400:
        return {
          message: serverMessage || "Invalid request. Please check your input.",
          status,
          isUserFriendly: true,
          ...(includeOriginal && { originalError: error })
        };
      case 401:
        return {
          message: "Your session has expired. Please log in again.",
          status,
          isUserFriendly: true,
          shouldLogout: true,
          ...(includeOriginal && { originalError: error })
        };
      case 403:
        return {
          message: "You don't have permission to perform this action.",
          status,
          isUserFriendly: true,
          shouldLogout: true,
          ...(includeOriginal && { originalError: error })
        };
      case 404:
        return {
          message: "The requested resource was not found.",
          status,
          isUserFriendly: true,
          ...(includeOriginal && { originalError: error })
        };
      case 429:
        return {
          message: "Too many requests. Please wait a moment and try again.",
          status,
          isUserFriendly: true,
          retryAfter: error.response.headers?.['retry-after'],
          ...(includeOriginal && { originalError: error })
        };
      case 500:
      case 502:
      case 503:
      case 504:
        return {
          message: "Our servers are experiencing issues. Please try again later.",
          status,
          isUserFriendly: true,
          isServerError: true,
          ...(includeOriginal && { originalError: error })
        };
      default:
        return {
          message: serverMessage || defaultMessage,
          status,
          isUserFriendly: !!serverMessage,
          ...(includeOriginal && { originalError: error })
        };
    }
  }
  
  // Handle network errors (no response)
  if (error.request) {
    return {
      message: "Unable to connect to the server. Please check your internet connection.",
      isNetworkError: true,
      isUserFriendly: true,
      ...(includeOriginal && { originalError: error })
    };
  }
  
  // Handle other errors (e.g., errors in request config)
  return {
    message: error.message || defaultMessage,
    isUserFriendly: false,
    ...(includeOriginal && { originalError: error })
  };
};

/**
 * Legacy getErrorMessage function for backward compatibility
 */
export const getErrorMessage = (error, fallback = "Something went wrong") => {
  const enhanced = enhanceError(error, { defaultMessage: fallback });
  return enhanced.message;
};
