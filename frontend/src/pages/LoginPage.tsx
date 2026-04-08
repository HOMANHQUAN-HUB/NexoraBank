import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { jwtDecode } from "jwt-decode";
import LoginForm from "../components/auth/LoginForm";
import type { LoginFormData as LoginFormValues } from "../components/auth/LoginForm";
import type { LoginResponse } from "../types/auth";
 
// ── JWT payload type ──────────────────────────────────────────
type JwtPayload = {
  sub: string;
  exp: number;
};
 
// ── Rate limit helpers ────────────────────────────────────────
const FAIL_KEY = "login_fail_count";
const LOCK_KEY = "login_lock_until";
const MAX_ATTEMPTS = 5;
const LOCK_MS = 5 * 60 * 1000;
 
function getNow() { return Date.now(); }
 
function getFailCount(): number {
  const n = Number(localStorage.getItem(FAIL_KEY));
  return Number.isFinite(n) ? n : 0;
}
function setFailCount(n: number) { localStorage.setItem(FAIL_KEY, String(n)); }
function clearFailCount() { localStorage.removeItem(FAIL_KEY); }
 
function getLockUntil(): number | null {
  const n = Number(localStorage.getItem(LOCK_KEY));
  return Number.isFinite(n) && n > 0 ? n : null;
}
function setLockUntil(ts: number) { localStorage.setItem(LOCK_KEY, String(ts)); }
function clearLock() { localStorage.removeItem(LOCK_KEY); }
 
// ── Helper: decode token, trả về payload nếu còn hạn ─────────
function getValidPayload(): JwtPayload | null {
  const token = localStorage.getItem("token");
  if (!token) return null;
  try {
    const payload = jwtDecode<JwtPayload>(token);
    if (payload.exp * 1000 > Date.now()) return payload;
    localStorage.removeItem("token");
    return null;
  } catch {
    localStorage.removeItem("token");
    return null;
  }
}
 
// ── Component ─────────────────────────────────────────────────
export default function LoginPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isLocked, setIsLocked] = useState(false);
 
  const navigate = useNavigate();
  const intervalRef = useRef<number | null>(null);
 
  // ── Redirect nếu đã có token hợp lệ ─────────────────────────
  useEffect(() => {
    const payload = getValidPayload();
    if (!payload) return;
    navigate("/dashboard", { replace: true });
  }, [navigate]);
 
  // ── Khởi tạo trạng thái lock ─────────────────────────────────
  useEffect(() => {
    const lockUntil = getLockUntil();
    if (lockUntil && lockUntil > getNow()) {
      setIsLocked(true);
      setErrorMsg("Too many attempts. Please try again later after 5 minutes.");
    } else {
      clearLock();
      setIsLocked(false);
    }
 
    intervalRef.current = window.setInterval(() => {
      const l = getLockUntil();
      if (l && l <= getNow()) {
        clearLock();
        clearFailCount();
        setIsLocked(false);
        setErrorMsg(null);
      }
    }, 1000);
 
    return () => {
      if (intervalRef.current) window.clearInterval(intervalRef.current);
    };
  }, []);
 
  const handleLogin = async (data: LoginFormValues): Promise<void> => {
    // ── Kiểm tra lock trước ───────────────────────────────────
    const lockUntil = getLockUntil();
    if (lockUntil && lockUntil > getNow()) {
      setIsLocked(true);
      setErrorMsg("Too many attempts. Please try again later after 5 minutes.");
      return;
    }
 
    setIsLoading(true);
    setErrorMsg(null);
 
    try {
      const response = await fetch("/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          username: data.username,
          password: data.password,
        }),
      });
 
      if (!response.ok) {
        if (response.status === 429) {
          setErrorMsg("Too many failed attempts from your network. Please try again later.");
          return;
        }
 
        const next = getFailCount() + 1;
        setFailCount(next);
 
        if (next > MAX_ATTEMPTS) {
          setLockUntil(getNow() + LOCK_MS);
          setIsLocked(true);
          setErrorMsg("Too many attempts. Please try again later after 5 minutes.");
          clearFailCount();
        } else {
          setErrorMsg("Invalid username or password. Try again.");
        }
        return;
      }
 
      const result = (await response.json()) as LoginResponse;
 
      // ── resetRequired = true → redirect ngay sang reset-password ─
      if (result.resetRequired) {
        clearFailCount();
        clearLock();
        navigate(
          `/reset-password?username=${encodeURIComponent(result.username)}`,
          { replace: true }
        );
        return;
      }
 
      // ── resetRequired = false → flow login bình thường ────────────
      localStorage.setItem("token", result.accessToken!);
 
      clearFailCount();
      clearLock();
      setIsLocked(false);
      setErrorMsg(null);
 
      navigate("/dashboard", { replace: true });
 
    } catch (err: any) {
      const next = getFailCount() + 1;
      setFailCount(next);
 
      if (next > MAX_ATTEMPTS) {
        setLockUntil(getNow() + LOCK_MS);
        setIsLocked(true);
        setErrorMsg("Too many attempts. Please try again later after 5 minutes.");
        clearFailCount();
      } else {
        setErrorMsg(err?.message ?? "Login failed");
      }
    } finally {
      setIsLoading(false);
    }
  };
 
  return (
    <div style={{ minHeight: "100vh" }}>
      <LoginForm
        onSubmit={handleLogin}
        isLoading={isLoading || isLocked}
        errorMessage={errorMsg ?? undefined}
      />
    </div>
  );
}