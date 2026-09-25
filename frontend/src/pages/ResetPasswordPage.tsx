// src/pages/ResetPasswordPage.tsx
import { useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import ResetPasswordForm from "../components/auth/ResetPasswordForm";
import axios from "axios";
import { api } from "../services/apiClient";
import type { ResetPasswordFormData } from "../types/auth";
 
export default function ResetPasswordPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const username = params.get("username") ?? "";

  const handleCancel = () => {
    navigate("/login", { replace: true });
  };
 
  const handleSubmit = async (data: ResetPasswordFormData): Promise<void> => {
    setIsLoading(true);
    setErrorMsg(null);
 
    try {
      await api.post("/auth/reset-password", {
        username,
        newPassword: data.newPassword,
      });
      navigate("/login?passwordReset=success", { replace: true });
    } catch (error) {
      if (axios.isAxiosError(error)) {
        const status = error.response?.status;
        if (status === 400) {
          setErrorMsg("Reset link is invalid or has expired. Please request a new one.");
        } else if (status === 403) {
          setErrorMsg("Password reset is not available for this account.");
        } else if (status === 429) {
          setErrorMsg("Too many attempts. Please try again later.");
        } else {
          setErrorMsg("Something went wrong. Please try again.");
        }
      }
    } finally {
      setIsLoading(false);
    }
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