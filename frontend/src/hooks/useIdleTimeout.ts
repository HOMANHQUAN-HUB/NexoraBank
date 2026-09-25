import { useEffect, useRef, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { logout } from "../services/authService";
 
const IDLE_MS = parseInt(import.meta.env.VITE_IDLE_MINUTES) * 60 * 1000;
const ACTIVITY_EVENTS = [
  "mousemove",
  "keydown",
  "click",
  "scroll",
  "touchstart",
] as const;
 
export function useIdleTimeout() {
  const navigate = useNavigate();
  const timerRef = useRef<number | null>(null);
  const handleLogout = useCallback(async () => {
    await logout();
    navigate("/login", { replace: true });
  }, [navigate]);
  const resetTimer = useCallback(() => {
    if (timerRef.current) window.clearTimeout(timerRef.current);
    timerRef.current = window.setTimeout(handleLogout, IDLE_MS);
  }, [handleLogout]);
 
  useEffect(() => {
    resetTimer();
    ACTIVITY_EVENTS.forEach((event) =>
      window.addEventListener(event, resetTimer, { passive: true })
    );
    return () => {
      if (timerRef.current) window.clearTimeout(timerRef.current);
      ACTIVITY_EVENTS.forEach((event) =>
        window.removeEventListener(event, resetTimer)
      );
    };
  }, [resetTimer]);
}