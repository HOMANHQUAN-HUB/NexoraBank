import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import LoginForm from "../components/auth/LoginForm";
import type { LoginFormData, LoginResponse } from "../types/auth";
import { api } from "../services/apiClient";
import { LOCK_MS, MAX_ATTEMPTS, clearFailCount, clearLock, getFailCount, getLockUntil, getNow, setFailCount, setLockUntil } from "../utils/loginRateLimit";
import { getValidPayload, saveTokens } from "../utils/token";

export default function LoginPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isLocked, setIsLocked] = useState(false);
  const navigate = useNavigate();
  const intervalRef = useRef<number | null>(null);

  useEffect(() => {
    if (getValidPayload()) navigate("/dashboard", { replace: true });
  }, [navigate]);

  // Rate Limiter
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

  const handleLogin = async (data: LoginFormData): Promise<void> => {
    const lockUntil = getLockUntil();
    if (lockUntil && lockUntil > getNow()) {
      setIsLocked(true);
      setErrorMsg("Too many attempts. Please try again later after 5 minutes.");
      return;
    }
    setIsLoading(true);
    setErrorMsg(null);
    try {
      const response = await api.post<LoginResponse>("/auth/login", {
        username: data.username,
        password: data.password,
      });
      const result = response.data;
      saveTokens(result.accessToken, result.refreshToken);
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
