// src/pages/OAuthCallbackPage.js
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import apiClient from "../api/apiClient";
import { ROUTES } from "../constants";

/**
 * OAuth Callback Handler Page
 * 
 * This page handles the redirect after Google OAuth login.
 * The backend sets an HTTP-only cookie with the ID token,
 * so we just need to fetch the user profile and redirect.
 */
const OAuthCallbackPage = () => {
    const navigate = useNavigate();
    const { loginWithJwt } = useAuth();
    const [error, setError] = useState(null);

    useEffect(() => {
        const handleCallback = async () => {
            try {
                // The backend has already set the id_token cookie
                // Now we need to get the user profile
                const response = await apiClient.get("/auth/me");

                if (response.data) {
                    // Store profile and mark as authenticated
                    // Using "session" as token since we're using cookie-based auth
                    loginWithJwt("session", response.data);

                    // Redirect to user details page
                    navigate(ROUTES.USER_DETAILS, { replace: true });
                }
            } catch (err) {
                console.error("OAuth callback error:", err);

                // Show user-friendly error message
                setError("Invalid User Redirecting to Login");

                // Redirect to login after 2 seconds
                setTimeout(() => {
                    navigate(ROUTES.LOGIN, { replace: true });
                }, 2000);
            }
        };

        handleCallback();
    }, [navigate, loginWithJwt]);

    if (error) {
        return (
            <div className="screen">
                <div className="card">
                    <h1 className="title" style={{ color: "crimson" }}>Invalid User</h1>
                    <p style={{ marginTop: "1rem", fontSize: "1.1rem" }}>
                        Redirecting to Login...
                    </p>
                </div>
            </div>
        );
    }

    return (
        <div className="screen">
            <div className="card">
                <h1 className="title">Signing you in...</h1>
                <div style={{
                    display: "flex",
                    justifyContent: "center",
                    marginTop: "2rem"
                }}>
                    <div className="spinner" style={{
                        width: "40px",
                        height: "40px",
                        border: "4px solid rgba(255,255,255,0.2)",
                        borderTop: "4px solid white",
                        borderRadius: "50%",
                        animation: "spin 1s linear infinite"
                    }}></div>
                </div>
            </div>
        </div>
    );
};

export default OAuthCallbackPage;
