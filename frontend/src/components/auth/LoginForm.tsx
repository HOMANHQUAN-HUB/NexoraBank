// src/components/auth/LoginForm.tsx
import { useEffect, useId, useRef, useState } from "react";
import styles from "./LoginForm.module.css";
import EyeOffIcon from "../icons/EyeOffIcon";
import EyeOnIcon from "../icons/EyeOnIcon";
import InfoIcon from "../icons/InfoIcon";
import type { LoginFormData } from "../../types/auth";
 
type Props = {
  onSubmit: (data: LoginFormData) => Promise<void> | void;
  isLoading?: boolean;
  errorMessage?: string;
  onForgotPassword?: () => void;
};
 
export default function LoginForm({
  onSubmit,
  isLoading = false,
  errorMessage,
  onForgotPassword,
}: Props) {
  const [showPassword, setShowPassword] = useState(false);
  const [form, setForm] = useState<LoginFormData>({ 
    username: "", 
    password: "" 
  });
  const [fieldErrors, setFieldErrors] = useState<{
    username?: string;
    password?: string;
  }>({});
 
  const unameId = useId();
  const passId = useId();
  const unameRef = useRef<HTMLInputElement | null>(null);
  const passRef = useRef<HTMLInputElement | null>(null);
 
  useEffect(() => {
    if (errorMessage) {
      if (unameRef.current) unameRef.current.focus();
      setFieldErrors({ username: " ", password: " " });
    } else {
      setFieldErrors({});
    }
  }, [errorMessage]);
 
  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (isLoading) return;
 
    const nextErrors: typeof fieldErrors = {};
    if (!form.username.trim()) nextErrors.username = "This field is required.";
    if (!form.password) nextErrors.password = "This field is required.";
    setFieldErrors(nextErrors);
 
    if (nextErrors.username) { unameRef.current?.focus(); return; }
    if (nextErrors.password) { passRef.current?.focus(); return; }
 
    onSubmit(form);
  };
 
  // Press & hold to show password
  const handlePressStart = () => setShowPassword(true);
  const handlePressEnd = () => setShowPassword(false);
 
  const uErr = Boolean(fieldErrors.username);
  const pErr = Boolean(fieldErrors.password);
 
  return (
    <div className={styles.frame}>
      <div className={styles.container}>
        <main className={styles.main}>
          <form className={styles.card} onSubmit={handleSubmit} noValidate>
            <h2 className={styles.cardTitle}>User Login</h2>
 
            {/* Banner lỗi tổng */}
            {Boolean(errorMessage) && (
              <div className={styles.errorBanner} role="alert" aria-live="assertive">
                <span className={styles.errorIcon} aria-hidden={true}>⚠️</span>
                <span>{errorMessage}</span>
              </div>
            )}
 
            {/* Username */}
            <label className={styles.label} htmlFor={unameId}>Username</label>
            <input
              ref={unameRef}
              id={unameId}
              className={`${styles.input} ${uErr ? styles.inputError : ""}`}
              type="text"
              autoCapitalize="none"
              autoComplete="username"
              placeholder="Enter your username"
              value={form.username}
              onChange={(e) => {
                setForm((f) => ({ ...f, username: e.target.value }));
                if (fieldErrors.username) setFieldErrors((prev) => ({ ...prev, username: undefined }));
              }}
              disabled={isLoading}
              aria-invalid={uErr}
              aria-describedby={uErr ? `${unameId}-err` : undefined}
            />
            {uErr && fieldErrors.username?.trim() && (
              <p id={`${unameId}-err`} className={styles.fieldErrorText}>
                {fieldErrors.username}
              </p>
            )}
 
            {/* Password */}
            <div className={styles.row}>
              <label className={styles.label} htmlFor={passId}>Password</label>
            </div>
            <div className={styles.passwordWrap}>
              <input
                ref={passRef}
                id={passId}
                className={`${styles.input} ${pErr ? styles.inputError : ""}`}
                type={showPassword ? "text" : "password"}
                autoComplete="current-password"
                placeholder="************"
                value={form.password}
                onChange={(e) => {
                  setForm((f) => ({ ...f, password: e.target.value }));
                  if (fieldErrors.password) setFieldErrors((prev) => ({ ...prev, password: undefined }));
                }}
                disabled={isLoading}
                aria-invalid={pErr}
                aria-describedby={pErr ? `${passId}-err` : undefined}
              />
              <button
                type="button"
                className={styles.eyeBtn}
                aria-label="Press and hold to show password"
                title="Press and hold to show password"
                disabled={isLoading}
                onMouseDown={handlePressStart}
                onTouchStart={handlePressStart}
                onMouseUp={handlePressEnd}
                onMouseLeave={handlePressEnd}
                onTouchEnd={handlePressEnd}
                onTouchCancel={handlePressEnd}
                onKeyDown={(e) => {
                  if (e.key === " " || e.key === "Enter") { e.preventDefault(); handlePressStart(); }
                }}
                onKeyUp={(e) => {
                  if (e.key === " " || e.key === "Enter") { e.preventDefault(); handlePressEnd(); }
                }}
              >
                {showPassword ? (
                  <EyeOffIcon />
                ) : (
                  <EyeOnIcon />
                )}
              </button>
            </div>
            {pErr && fieldErrors.password?.trim() && (
              <p id={`${passId}-err`} className={styles.fieldErrorText}>
                {fieldErrors.password}
              </p>
            )}
 
            {/* Forgot + tooltip */}
            <div className={styles.forgotRow}>
              <button
                type="button"
                className={styles.link}
                onClick={onForgotPassword}
                onMouseEnter={(e) => {
                  const tooltip = (e.currentTarget.nextSibling as HTMLElement) ?? null;
                  tooltip?.classList.add(styles.tooltipVisible);
                }}
                onMouseLeave={(e) => {
                  const tooltip = (e.currentTarget.nextSibling as HTMLElement) ?? null;
                  tooltip?.classList.remove(styles.tooltipVisible);
                }}
              >
                Forgot your password?
              </button>
              <div className={styles.tooltip} role="tooltip">
                Contact your admin to reset password
              </div>
              <span className={styles.helpIcon} aria-hidden={true}>
                <InfoIcon />
              </span>
            </div>
 
            {/* Submit */}
            <button
              type="submit"
              className={styles.submitBtn}
              disabled={isLoading}
            >
              {isLoading ? "Logging in…" : "Login"}
            </button>
          </form>
        </main>
      </div>
    </div>
  );
}