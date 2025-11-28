// src/auth/AuthContext.js
import { createContext, useContext, useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import apiClient from "../api/apiClient";

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const navigate = useNavigate();
  const [token, setToken] = useState(localStorage.getItem("authToken"));
  const [profile, setProfile] = useState(
    token ? JSON.parse(localStorage.getItem("authProfile") || "null") : null
  );

  const loginWithJwt = (newToken, newProfile) => {
    setToken(newToken);
    setProfile(newProfile);
    localStorage.setItem("authToken", newToken);
    localStorage.setItem("authProfile", JSON.stringify(newProfile));
  };

  // Backward-compatible alias for existing callers
  const login = loginWithJwt;

  const logout = () => {
    // Clear frontend auth state immediately
    setToken(null);
    setProfile(null);
    localStorage.removeItem("authToken");
    localStorage.removeItem("authProfile");

    // Try to clear backend session (don't wait for it)
    apiClient.get("/signout").catch(() => {
      // Ignore errors - frontend is already logged out
    });

    // Use navigate instead of window.location for smooth transition
    navigate("/login", { replace: true });
  };

  // Support cookie-based OAuth login: if no JWT in localStorage,
  // try to hydrate auth state from /auth/me using the id_token cookie.
  useEffect(() => {
    // Listen for 401 events from apiClient
    const handleUnauthorized = () => {
      logout();
    };
    window.addEventListener("auth:unauthorized", handleUnauthorized);

    if (!token && !profile) {
      let cancelled = false;
      (async () => {
        try {
          const res = await apiClient.get("/auth/me");
          if (!cancelled) {
            setProfile(res.data);
            // Mark as authenticated for this session without persisting a JWT
            setToken("session");
          }
        } catch {
          // not logged in via cookie
        }
      })();
      return () => {
        cancelled = true;
        window.removeEventListener("auth:unauthorized", handleUnauthorized);
      };
    }

    return () => {
      window.removeEventListener("auth:unauthorized", handleUnauthorized);
    };
  }, [token, profile]);

  const value = { token, profile, login, loginWithJwt, logout, isAuthenticated: !!token };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => useContext(AuthContext);
