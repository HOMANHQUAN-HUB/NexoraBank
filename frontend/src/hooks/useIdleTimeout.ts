import { useEffect, useRef, useCallback } from "react";
import { useNavigate } from "react-router-dom";
 
const IDLE_MS = 1 * 60 * 1000; // 5 phút
 
const ACTIVITY_EVENTS = [
  "mousemove",
  "keydown",
  "click",
  "scroll",
  "touchstart",
] as const;
 
export function useIdleTimeout() {
  const navigate   = useNavigate();
  const timerRef   = useRef<number | null>(null);
 
  const logout = useCallback(() => {
    // Xoá token
    localStorage.removeItem("token");
 
    const token = localStorage.getItem("token");
    fetch("http://localhost:8080/api/v1/auth/logout", { method: "POST", headers: { Authorization: `Bearer ${token}` } });
 
    navigate("/login", { replace: true });
  }, [navigate]);
 
  const resetTimer = useCallback(() => {
    if (timerRef.current) window.clearTimeout(timerRef.current);
    timerRef.current = window.setTimeout(logout, IDLE_MS);
  }, [logout]);
 
  useEffect(() => {
    // Bắt đầu đếm khi mount
    resetTimer();
 
    // Gắn event listeners
    ACTIVITY_EVENTS.forEach((event) =>
      window.addEventListener(event, resetTimer, { passive: true })
    );
 
    return () => {
      // Cleanup khi unmount
      if (timerRef.current) window.clearTimeout(timerRef.current);
      ACTIVITY_EVENTS.forEach((event) =>
        window.removeEventListener(event, resetTimer)
      );
    };
  }, [resetTimer]);
}