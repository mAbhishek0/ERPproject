// src/pages/SalaryHistoryPage.js
import { useEffect, useState } from "react";
import apiClient from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import { getErrorMessage } from "../utils/errors";
import { useNavigate } from "react-router-dom";
import { ROUTES } from "../constants";

const SalaryHistoryPage = () => {
  const { profile, logout } = useAuth();
  const navigate = useNavigate();
  const [rows, setRows] = useState([]);
  const [error, setError] = useState("");

  const handleDownload = async (year, month) => {
    try {
      const employeeId = profile.id;
      const res = await apiClient.get(
        `/employees/${employeeId}/salary/${year}/${month}/slip`,
        { responseType: "blob" }
      );

      const blob = new Blob([res.data], { type: "application/pdf" });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      const dispo = res.headers?.["content-disposition"];
      const nameMatch = dispo && dispo.match(/filename="?([^";]+)"?/i);
      a.download = nameMatch?.[1] || `salary-slip-${year}-${month}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (e) {
      setError(getErrorMessage(e, "Failed to download salary slip"));
    }
  };

  useEffect(() => {
    if (!profile) return;
    const ac = new AbortController();
    (async () => {
      try {
        setError("");
        const employeeId = profile.id;
        const response = await apiClient.get(
          `/employees/${employeeId}/salary-history`,
          { signal: ac.signal }
        );
        setRows(response.data);
      } catch (err) {
        const isCanceled = (apiClient.isCancel && apiClient.isCancel(err))
          || err?.code === 'ERR_CANCELED'
          || err?.name === 'CanceledError'
          || err?.message === 'canceled';
        if (!isCanceled) {
          setError(getErrorMessage(err, "Failed to load salary history"));
        }
      } finally {
        // no-op
      }
    })();
    return () => ac.abort();
  }, [profile]);

  if (!profile) return null;

  return (
    <div className="screen">
      <div className="card" style={{ width: "min(900px, 95vw)" }}>
        <div className="page-header">
          <div>
            <h1 className="title" style={{ marginBottom: '5px' }}>
              {profile?.fullName}'s Dashboard
            </h1>
            <span className="text-muted">Employee Code: {profile?.employeeCode}</span>
            <br />
            <span className="text-muted">Current Monthly Salary: ${profile?.currentMonthlySalary}</span>
          </div>
          <div style={{ display: "flex", gap: 8 }}>
            <button
              className="btn-gradient"
              style={{ width: "auto", padding: "0.6rem 0.9rem" }}
              onClick={() => navigate(ROUTES.USER_DETAILS)}
            >
              Back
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
        {error && <div className="text-muted mt-2" style={{ color: "crimson" }}>{error}</div>}
        <table className="table mt-4">
          <thead>
            <tr>
              <th>Year</th>
              <th>Month</th>
              <th>Payment Date</th>
              <th>Gross</th>
              <th>Deductions</th>
              <th>Net</th>
              <th>Remarks</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((p) => (
              <tr key={p.id}>
                <td>{p.payYear}</td>
                <td>{p.payMonth}</td>
                <td>{p.paymentDate}</td>
                <td>{p.grossAmount}</td>
                <td>{p.totalDeductions}</td>
                <td>{p.netAmount}</td>
                <td>{p.remarks}</td>
                <td>
                  <button
                    className="btn-gradient"
                    style={{ width: "auto", padding: "0.6rem 0.9rem" }}
                    onClick={() => handleDownload(p.payYear, p.payMonth)}
                  >
                    Download Slip
                  </button>
                </td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr>
                <td colSpan="8" className="text-muted" style={{ textAlign: "center" }}>
                  No salary records yet
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default SalaryHistoryPage;
