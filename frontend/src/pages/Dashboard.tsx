import { useState } from "react";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
 
export default function Dashboard() {
  const [menuOpen, setMenuOpen] = useState(false);
 
  return (
    <div style={{ display: "flex", height: "100vh" }}>
      <Sidebar onOpenMenu={() => setMenuOpen(true)} />
 
      <div
        style={{
          flex: 1,
          background: "#f2f3f5",
          padding: "80px 60px",
          display: "flex",
          alignItems: "center",        // ← đổi từ "flex-start" → "center"
          justifyContent: "flex-start"
        }}
      >
        <h1
          style={{
            fontWeight: "700",
            fontSize: "50px",
            color: "#0b1020",
            margin: 0,
            marginTop: "250px"
          }}
        >
          Welcome to Xtreme Wealth
        </h1>
      </div>
 
      <MenuOverlay visible={menuOpen} onClose={() => setMenuOpen(false)} />
    </div>
  );
}