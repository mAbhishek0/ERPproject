// src/router/ProtectedRoute.js
import { Navigate, useLocation } from "react-router-dom";
import { useEffect, useState } from "react";
import { useAuth } from "../auth/AuthContext";
import { ROUTES } from "../constants";
import apiClient from "../api/apiClient";

const ProtectedRoute = ({ children }) => {
  const { isAuthenticated, logout } = useAuth();
  const location = useLocation();
  const [checking, setChecking] = useState(true);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        await apiClient.get("/auth/me");
      } catch (e) {
        if (!cancelled) {
          logout();
        }
      } finally {
        if (!cancelled) setChecking(false);
      }
    })();
    return () => { cancelled = true; };
  }, [location.key]);

  if (!isAuthenticated || checking) {
    if (!isAuthenticated) return <Navigate to={ROUTES.LOGIN} replace />;
    return null; // No spinner; allow subtle transition after render
  }

  return children;
};

export default ProtectedRoute;
