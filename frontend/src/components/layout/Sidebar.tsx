import { useNavigate } from "react-router-dom";
import "./Sidebar.css";
import axios from "axios";
 
export default function Sidebar({ onOpenMenu }: { onOpenMenu: () => void }) {
  const navigate = useNavigate();
 
  const logout = async () => {
    const token = localStorage.getItem("accessToken");

    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");

    if (token) {
      try {
        await axios.post("http://localhost:8080/api/v1/auth/logout", null, {
          headers: { Authorization: `Bearer ${token}` },
        });
      } catch {
        // Bỏ qua lỗi — local đã clear rồi
      }
    }

    navigate("/login", { replace: true });
  };
 
  return (
    <div className="sidebar">
 
      <div className="sidebar-top">
 
        {/* Home */}
        <button className="sideBtn" onClick={() => navigate("/dashboard")}>
          <svg width="30" height="30" viewBox="0 0 24 24" fill="none"
            stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
            <path d="M3 9.5L12 3l9 6.5V20a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V9.5z" />
            <polyline points="9 21 9 12 15 12 15 21" />
          </svg>
        </button>
 
        {/* Menu */}
        <button className="sideBtn" onClick={onOpenMenu}>
          <svg width="30" height="30" viewBox="0 0 24 24" fill="none"
            stroke="currentColor" strokeWidth="1.8" strokeLinecap="round">
            <line x1="3" y1="6" x2="21" y2="6" />
            <line x1="3" y1="12" x2="21" y2="12" />
            <line x1="3" y1="18" x2="21" y2="18" />
          </svg>
        </button>
 
        <div className="sidebar-divider" />
 
      </div>
 
      <div className="sidebar-bottom">
 
        <div className="sidebar-divider" />
 
        {/* Profile */}
        <button className="sideBtn">
          <svg width="30" height="30" viewBox="0 0 24 24" fill="none"
            stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
            <circle cx="12" cy="8" r="4" />
            <path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" />
          </svg>
        </button>
 
        {/* Logout */}
        <button className="sideBtn" onClick={logout}>
          <svg width="30" height="30" viewBox="0 0 24 24" fill="none"
            stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
            <path d="M9 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h4" />
            <polyline points="16 17 21 12 16 7" />
            <line x1="21" y1="12" x2="9" y2="12" />
          </svg>
        </button>
 
      </div>
 
    </div>
  );
}