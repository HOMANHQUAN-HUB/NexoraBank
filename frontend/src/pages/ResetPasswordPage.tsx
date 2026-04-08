// src/pages/ResetPasswordPage.tsx
import { useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import ResetPasswordForm from "../components/auth/ResetPasswordForm";
import type { ResetPasswordFormData } from "../components/auth/ResetPasswordForm";
 
/**
 * Usage:
 *   Route: /reset-password?token=<JWT>&username=<username>
 *
 * The backend endpoint expected:
 *   POST /auth/reset-password
 *   Body: { token: string; newPassword: string }
 *   Response 200 → success
 */
export default function ResetPasswordPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
 
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const username = params.get("username") ?? "";
 
  const handleSubmit = async (data: ResetPasswordFormData): Promise<void> => {
    setIsLoading(true);
    setErrorMsg(null);
 
    try {
      const response = await fetch("/auth/reset-password", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          username,           // lấy từ URL param
          newPassword: data.newPassword,
        }),
      });
 
      if (!response.ok) {
        if (response.status === 400) {
          setErrorMsg("Reset link is invalid or has expired. Please request a new one.");
          return;
        }
        if (response.status === 403) {
          setErrorMsg("Password reset is not available for this account.");
          return;
        }
        if (response.status === 429) {
          setErrorMsg("Too many attempts. Please try again later.");
          return;
        }
        setErrorMsg("Something went wrong. Please try again.");
        return;
      }
 
      // Success → redirect to login with a success flag
      navigate("/login?passwordReset=success", { replace: true });
    } catch {
      setErrorMsg("Network error. Please check your connection and try again.");
    } finally {
      setIsLoading(false);
    }
  };
 
  const handleCancel = () => {
    navigate("/login", { replace: true });
  };
 
  return (
    <div style={{ minHeight: "100vh" }}>
      <ResetPasswordForm
        username={username}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
        isLoading={isLoading}
        errorMessage={errorMsg ?? undefined}
      />
    </div>
  );
}