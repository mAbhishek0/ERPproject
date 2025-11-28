// src/pages/LoginPage.js
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import apiClient from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import { getErrorMessage } from "../utils/errors";
import { ROUTES } from "../constants";

const LoginPage = () => {
  const [email, setEmail] = useState("employee1@example.com");
  const [password, setPassword] = useState("password123");
  const [error, setError] = useState("");

  const navigate = useNavigate();
  const { loginWithJwt } = useAuth();

  // ---- Standard Login Handler ----
  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    try {
      const response = await apiClient.post("/auth/login", { email, password });
      const { token, profile } = response.data;
      loginWithJwt(token, profile);
      // Navigate to user details page first
      navigate(ROUTES.USER_DETAILS);
    } catch (err) {
      if (err?.response?.status === 401) {
        setError("User not in database");
      } else {
        setError(getErrorMessage(err, "Invalid email or password"));
      }
    }
  };

  return (
    <div className="screen">
      <div className="card">
        <h1 className="title">Log In</h1>



        <div aria-live="assertive" role="alert" className="sr-only" style={{ position: "absolute", left: "-9999px" }}>{error}</div>
        <div style={{ minHeight: "1.25rem", marginBottom: "1rem" }}>
          {error && (
            <div className="text-muted mt-2" style={{ color: "crimson" }}>
              {error}
            </div>
          )}
        </div>

        {/* Standard Email/Password Form */}
        <form className="form" onSubmit={handleSubmit}>
          <label className="label" htmlFor="email">Email Address</label>
          <input
            id="email"
            className="input"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="me@example.com"
            autoComplete="username"
          />

          <label className="label" htmlFor="password">Password</label>
          <input
            id="password"
            className="input"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="••••••••••"
            autoComplete="current-password"
          />

          <button type="submit" className="btn-gradient mt-4">Submit</button>
        </form>

        {/* Divider */}
        <div style={{
          display: "flex",
          alignItems: "center",
          margin: "2rem 0",
          gap: "1rem"
        }}>
          <div style={{ flex: 1, height: "1px", background: "rgba(255,255,255,0.2)" }}></div>
          <span style={{ color: "rgba(255,255,255,0.6)", fontSize: "0.875rem" }}>OR</span>
          <div style={{ flex: 1, height: "1px", background: "rgba(255,255,255,0.2)" }}></div>
        </div>

        {/* Google OAuth Button */}
        <button
          type="button"
          onClick={() => {
            // Clear any existing auth data before OAuth login
            localStorage.removeItem("authToken");
            localStorage.removeItem("authProfile");
            // Redirect to backend OAuth endpoint
            window.location.href = "http://localhost:8080/oauth2/login";
          }}
          className="btn-google"
          style={{
            width: "100%",
            padding: "0.75rem",
            borderRadius: "8px",
            border: "1px solid rgba(255,255,255,0.2)",
            background: "white",
            color: "#333",
            fontSize: "1rem",
            fontWeight: 500,
            cursor: "pointer",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            gap: "0.75rem",
            transition: "all 0.2s ease",
          }}
          onMouseEnter={(e) => {
            e.currentTarget.style.transform = "translateY(-2px)";
            e.currentTarget.style.boxShadow = "0 4px 12px rgba(0,0,0,0.15)";
          }}
          onMouseLeave={(e) => {
            e.currentTarget.style.transform = "translateY(0)";
            e.currentTarget.style.boxShadow = "none";
          }}
        >
          <svg width="18" height="18" viewBox="0 0 18 18" xmlns="http://www.w3.org/2000/svg">
            <g fill="none" fillRule="evenodd">
              <path d="M17.6 9.2l-.1-1.8H9v3.4h4.8C13.6 12 13 13 12 13.6v2.2h3a8.8 8.8 0 0 0 2.6-6.6z" fill="#4285F4" />
              <path d="M9 18c2.4 0 4.5-.8 6-2.2l-3-2.2a5.4 5.4 0 0 1-8-2.9H1V13a9 9 0 0 0 8 5z" fill="#34A853" />
              <path d="M4 10.7a5.4 5.4 0 0 1 0-3.4V5H1a9 9 0 0 0 0 8l3-2.3z" fill="#FBBC05" />
              <path d="M9 3.6c1.3 0 2.5.4 3.4 1.3L15 2.3A9 9 0 0 0 1 5l3 2.4a5.4 5.4 0 0 1 5-3.7z" fill="#EA4335" />
            </g>
          </svg>
          Sign in with Google
        </button>

      </div>
    </div>
  );
};

export default LoginPage;