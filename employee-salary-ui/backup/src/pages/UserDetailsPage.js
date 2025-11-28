// src/pages/UserDetailsPage.js
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { ROUTES } from "../constants";
import apiClient from "../api/apiClient";

const UserDetailsPage = () => {
  const { profile, logout } = useAuth();
  const [details, setDetails] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        // Fetch freshest profile from backend (includes department fields)
        const res = await apiClient.get("/auth/me");
        if (!cancelled) setDetails(res.data);
      } catch {
        // fall back to context profile
        if (!cancelled) setDetails(profile || null);
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => { cancelled = true; };
  }, [profile]);

  if (!profile && loading) return null;
  const data = details || profile;
  if (!data) return null;

  // Build public URL for the user's photograph. If value is relative, prefix with backend /uploads
  const backendBase = process.env.REACT_APP_BACKEND_BASE_URL || "http://localhost:8080";
  const buildPhotoUrl = (p) => {
    if (!p) return null;
    if (/^https?:\/\//i.test(p)) return p;
    // Normalize: remove leading slashes and an optional leading 'uploads/' to avoid double-prefix
    let cleaned = String(p).replace(/^\/+/, "");
    cleaned = cleaned.replace(/^uploads\//i, "");
    return `${backendBase}/uploads/${cleaned}`;
  };
  const photoUrl = buildPhotoUrl(data.photographPath);

  return (
    <div className="screen">
      <div className="card" style={{ width: "min(900px, 96vw)" }}>
        <h1 className="title" style={{ marginBottom: "0.5rem" }}>User Details</h1>
        <div className="text-muted" style={{ marginBottom: "1rem" }}>
          Review your information before viewing salary history.
        </div>

        <div style={{ display: 'flex', gap: 24, alignItems: 'flex-start' }}>
          {/* Left: details table */}
          <div style={{ flex: 1 }}>
            <div className="table mt-2" style={{ width: "100%" }}>
              <div style={{ display: 'grid', gridTemplateColumns: '180px 1fr', rowGap: 8 }}>
                <div className="text-muted">Full Name</div>
                <div>{data.fullName}</div>

                <div className="text-muted">Email</div>
                <div>{data.email}</div>

                <div className="text-muted">Employee Code</div>
                <div>{data.employeeCode}</div>

                <div className="text-muted">Department ID</div>
                <div>{data.departmentId ?? '-'}</div>

                <div className="text-muted">Department</div>
                <div>{data.departmentName ?? '-'}</div>

                <div className="text-muted">Join Date</div>
                <div>{data.joinDate}</div>

                <div className="text-muted">Active</div>
                <div>{data.active ? 'Yes' : 'No'}</div>

                <div className="text-muted">Current Monthly Salary</div>
                <div>${data.currentMonthlySalary}</div>
              </div>
            </div>

            <div style={{ marginTop: "1.25rem", display: "flex", gap: 8 }}>
              <button
                className="btn-gradient"
                style={{ width: "auto", padding: "0.6rem 0.9rem" }}
                onClick={() => navigate(ROUTES.SALARY_HISTORY)}
              >
                View Salary History
              </button>
              <button
                className="btn-gradient-red"
                style={{ width: "auto", padding: "0.6rem 0.9rem" }}
                onClick={logout}
              >
                Logout
              </button>
            </div>
          </div>

          {/* Right: user photo */}
          <div style={{ width: 240, alignSelf: 'stretch' }}>
            <div style={{
              width: '100%',
              aspectRatio: '1 / 1',
              border: '1px solid #e4e7ef',
              borderRadius: 8,
              overflow: 'hidden',
              background: '#f6f7fb',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}>
              {photoUrl ? (
                <img
                  src={photoUrl}
                  alt="User"
                  style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                />
              ) : (
                <div className="text-muted" style={{ padding: 16, textAlign: 'center' }}>
                  No photo available
                </div>
              )}
            </div>

          </div>
        </div>
      </div>
    </div>
  );
};

export default UserDetailsPage;
