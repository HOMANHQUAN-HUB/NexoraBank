import { useNavigate } from "react-router-dom";
import "./Sidebar.css";
import HomeIcon from "../icons/HomeIcon";
import MenuIcon from "../icons/MenuIcon";
import ProfileIcon from "../icons/ProfileIcon";
import LogoutIcon from "../icons/LogoutIcon";
import { logout } from "../../services/authService";

type Props = {
  onOpenMenu: () => void;
};
 
export default function Sidebar({ onOpenMenu }: Props) {
  const navigate = useNavigate();
  const handleLogout = async () => {
    await logout();
    navigate("/login", { replace: true });
  };
 
  return (
    <div className="sidebar">
      <div className="sidebar-top">
        {/* Home */}
        <button className="sideBtn" onClick={() => navigate("/dashboard")}>
          <HomeIcon />
        </button>
        {/* Menu */}
        <button className="sideBtn" onClick={onOpenMenu}>
          <MenuIcon />
        </button>
        <div className="sidebar-divider" />
      </div>
      <div className="sidebar-bottom">
        <div className="sidebar-divider" />
          {/* Profile */}
          <button className="sideBtn">
            <ProfileIcon />
          </button>
          {/* Logout */}
          <button className="sideBtn" onClick={handleLogout}>
            <LogoutIcon />
          </button>
      </div>
    </div>
  );
}