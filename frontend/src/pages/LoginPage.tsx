import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { jwtDecode } from "jwt-decode";
import LoginForm from "../components/auth/LoginForm";
import type { LoginFormData as LoginFormValues } from "../components/auth/LoginForm";
import axios from "axios";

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

function getValidPayload(): JwtPayload | null {
  const token = localStorage.getItem("accessToken");
  if (!token) return null;
  try {
    const payload = jwtDecode<JwtPayload>(token);
    if (payload.exp * 1000 > Date.now()) return payload;
    localStorage.removeItem("accessToken");
    return null;
  } catch {
    localStorage.removeItem("accessToken");
    return null;
  }
}

// ── LoginResponse type khớp với backend ──────────────────────
type LoginResponse = {
  id: number;
  accessToken: string;
  refreshToken: string;
  username: string;
  role: string;
  lastLogin: string;
};

// ── Component ─────────────────────────────────────────────────
export default function LoginPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isLocked, setIsLocked] = useState(false);

  const navigate = useNavigate();
  const intervalRef = useRef<number | null>(null);

  // Redirect nếu đã có token hợp lệ
  useEffect(() => {
    if (getValidPayload()) navigate("/dashboard", { replace: true });
  }, [navigate]);

  // Khởi tạo trạng thái lock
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
    const lockUntil = getLockUntil();
    if (lockUntil && lockUntil > getNow()) {
      setIsLocked(true);
      setErrorMsg("Too many attempts. Please try again later after 5 minutes.");
      return;
    }

    setIsLoading(true);
    setErrorMsg(null);

    try {
      const response = await axios.post("http://localhost:8080/api/v1/auth/login", {
        username: data.username,
        password: data.password,
      });

      const result = response.data as LoginResponse;

      // Lưu token và navigate
      localStorage.setItem("accessToken", result.accessToken);
      localStorage.setItem("refreshToken", result.refreshToken);

      clearFailCount();
      clearLock();
      setIsLocked(false);
      setErrorMsg(null);

      navigate("/dashboard", { replace: true });

    } catch (err: unknown) {
      const next = getFailCount() + 1;
      setFailCount(next);

      if (next > MAX_ATTEMPTS) {
        setLockUntil(getNow() + LOCK_MS);
        setIsLocked(true);
        setErrorMsg("Too many attempts. Please try again later after 5 minutes.");
        clearFailCount();
      } else {
        setErrorMsg(err instanceof Error ? err.message : "Login failed");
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