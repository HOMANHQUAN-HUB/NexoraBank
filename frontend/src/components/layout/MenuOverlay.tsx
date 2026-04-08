import "./MenuOverlay.css";
import { useNavigate } from "react-router-dom";
 
export default function MenuOverlay({ visible, onClose }: any) {
  const navigate = useNavigate();
 
  if (!visible) return null;
 
  return (
    <div className="overlay-container">
      <div className="overlay-header">
        <h2>Menu</h2>
        <button className="closeBtn" onClick={onClose}>✕</button>
      </div>
 
      <div className="overlay-search">
        <input className="overlay-input" placeholder="Search menu items" />
      </div>
 
      <div className="overlay-card">
        <h3 style={{ fontWeight: 700, fontSize: "30px" }}>Party Maintenance</h3>
 
        <div className="menu-grid">
  <button
    className="menu-item"
    onClick={() => {
      navigate("/investor/new");
      onClose();
    }}
  >
    Investors
  </button>
  <div className="menu-item">Menu Item</div>
  <div className="menu-item">Menu Item</div>
  <div className="menu-item">Menu Item</div>
 
  {/* ← thêm hàng 2 */}
  <div className="menu-item">Menu Item</div>
  <div className="menu-item">Menu Item</div>
  <div className="menu-item">Menu Item</div>
  <div className="menu-item">Menu Item</div>
</div>
      </div>
    </div>
  );
}