import { Navigate } from "react-router-dom";
import { useIdleTimeout } from "../hooks/useIdleTimeout";
 
function PrivateLayout({ children }: { children: React.ReactNode }) {
  useIdleTimeout();
  return <>{children}</>;
}
 
export default function PrivateRoute({ children }: { children: React.ReactNode }) {
  const token = localStorage.getItem("accessToken"); 
  if (!token) return <Navigate to="/login" replace />;
  return <PrivateLayout>{children}</PrivateLayout>;
}