// src/components/PrivateRoute.tsx
import { Navigate } from "react-router-dom";
import { useIdleTimeout } from "../hooks/useIdleTimeout";
 
function PrivateLayout({ children }: { children: React.ReactNode }) {
  useIdleTimeout(); // ← chỉ active khi đã login
  return <>{children}</>;
}
 
export default function PrivateRoute({ children }: { children: React.ReactNode }) {
  const token = localStorage.getItem("accessToken");  // ← đổi "token" thành "accessToken"
  if (!token) return <Navigate to="/login" replace />;

  return <PrivateLayout>{children}</PrivateLayout>;
}