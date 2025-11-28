// src/App.js
import { BrowserRouter, Routes, Route, Navigate, useLocation } from "react-router-dom";
import { AuthProvider } from "./auth/AuthContext";
import LoginPage from "./pages/LoginPage";
import SalaryHistoryPage from "./pages/SalaryHistoryPage";
import UserDetailsPage from "./pages/UserDetailsPage"; // NEW: intermediate user details page
import OAuthCallbackPage from "./pages/OAuthCallbackPage"; // OAuth callback handler
import ProtectedRoute from "./router/ProtectedRoute";

const RouteTransitions = () => {
  const location = useLocation();

  return (
    <div key={location.pathname} className="page-transition-enter">
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/oauth/callback" element={<OAuthCallbackPage />} />
        <Route
          path="/user-details"
          element={
            <ProtectedRoute>
              <UserDetailsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/salary-history"
          element={
            <ProtectedRoute>
              <SalaryHistoryPage />
            </ProtectedRoute>
          }
        />
        {/* default route */}
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </div>
  );
};

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <RouteTransitions />
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
