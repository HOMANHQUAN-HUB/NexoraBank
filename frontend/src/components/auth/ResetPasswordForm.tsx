// src/components/auth/ResetPasswordForm.tsx
import { useId, useRef, useState } from "react";
import styles from "./ResetPasswordForm.module.css";
 
// ── Types ────────────────────────────────────────────────────
export type ResetPasswordFormData = {
  newPassword: string;
  confirmPassword: string;
};
 
type Props = {
  /** Shown as read-only at the top of the card */
  username: string;
  onSubmit: (data: ResetPasswordFormData) => Promise<void> | void;
  onCancel?: () => void;
  isLoading?: boolean;
  /** Server-level error message (e.g. token expired) */
  errorMessage?: string;
};
 
// ── Validation helpers ────────────────────────────────────────
type PasswordRules = {
  minLength: boolean;
  hasNumber: boolean;
  hasLetter: boolean;
};
 
function checkPassword(value: string): PasswordRules {
  return {
    minLength: value.length >= 8,
    hasNumber: /\d/.test(value),
    hasLetter: /[a-zA-Z]/.test(value),
  };
}
 
function allRulesPassed(rules: PasswordRules): boolean {
  return rules.minLength && rules.hasNumber && rules.hasLetter;
}
 
// ── Eye SVG icons ─────────────────────────────────────────────
function EyeIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
      <path
        d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7S1 12 1 12Z"
        stroke="currentColor"
        strokeWidth="2"
      />
      <circle cx="12" cy="12" r="3" stroke="currentColor" strokeWidth="2" />
    </svg>
  );
}
 
function EyeOffIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
      <path d="M3 3l18 18" stroke="currentColor" strokeWidth="2" />
      <path
        d="M10.5 10.7C10.2 11.1 10 11.6 10 12c0 1.1.9 2 2 2 .4 0 .9-.2 1.3-.5"
        stroke="currentColor"
        strokeWidth="2"
      />
      <path
        d="M12 5c-5.5 0-9 5.5-9 7 0 .5 1.8 3.2 4.9 4.9M21 12c0-.8-2.1-5.8-7.5-6.8"
        stroke="currentColor"
        strokeWidth="2"
      />
    </svg>
  );
}
 
// ── Component ─────────────────────────────────────────────────
export default function ResetPasswordForm({
  username,
  onSubmit,
  onCancel,
  isLoading = false,
  errorMessage,
}: Props) {
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
 
  const [showNew, setShowNew] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
 
  // Track if the user has ever touched each field (to show validation)
  const [touchedNew, setTouchedNew] = useState(false);
  const [touchedConfirm, setTouchedConfirm] = useState(false);
 
  const newPassId = useId();
  const confirmId = useId();
  const newPassRef = useRef<HTMLInputElement>(null);
 
  const rules = checkPassword(newPassword);
  const passwordValid = allRulesPassed(rules);
 
  // Only show mismatch error after confirm has been touched
  const confirmMismatch =
    touchedConfirm && confirmPassword !== "" && newPassword !== confirmPassword;
 
  // ── Handlers ────────────────────────────────────────────────
  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (isLoading) return;
 
    // Force show all validation
    setTouchedNew(true);
    setTouchedConfirm(true);
 
    if (!passwordValid) {
      newPassRef.current?.focus();
      return;
    }
    if (newPassword !== confirmPassword) {
      return;
    }
 
    onSubmit({ newPassword, confirmPassword });
  };
 
  // Press-and-hold eye
  const makePressHandlers = (
    setter: (v: boolean) => void
  ): React.HTMLAttributes<HTMLButtonElement> => ({
    onMouseDown: () => setter(true),
    onTouchStart: () => setter(true),
    onMouseUp: () => setter(false),
    onMouseLeave: () => setter(false),
    onTouchEnd: () => setter(false),
    onTouchCancel: () => setter(false),
    onKeyDown: (e) => {
      if (e.key === " " || e.key === "Enter") { e.preventDefault(); setter(true); }
    },
    onKeyUp: (e) => {
      if (e.key === " " || e.key === "Enter") { e.preventDefault(); setter(false); }
    },
  });
 
  // ── Render ───────────────────────────────────────────────────
  return (
    <div className={styles.frame}>
      <div className={styles.container}>
        <main className={styles.main}>
          <form className={styles.card} onSubmit={handleSubmit} noValidate>
            <h2 className={styles.cardTitle}>Reset Password</h2>
 
            {/* Server error banner */}
            {errorMessage && (
              <div className={styles.errorBanner} role="alert" aria-live="assertive">
                <span className={styles.errorIcon} aria-hidden>⚠️</span>
                <span>{errorMessage}</span>
              </div>
            )}
 
            {/* Read-only username */}
            <div className={styles.usernameSection}>
              <span className={styles.usernameLabel}>Username</span>
              <p className={styles.usernameValue}>{username}</p>
            </div>
 
            {/* New Password */}
            <label className={styles.label} htmlFor={newPassId}>
              New Password <span className={styles.required}>*</span>
            </label>
            <div className={styles.passwordWrap}>
              <input
                ref={newPassRef}
                id={newPassId}
                className={`${styles.input} ${
                  touchedNew && !passwordValid ? styles.inputError : ""
                }`}
                type={showNew ? "text" : "password"}
                autoComplete="new-password"
                placeholder="Enter new password"
                value={newPassword}
                disabled={isLoading}
                onChange={(e) => {
                  setNewPassword(e.target.value);
                  if (!touchedNew) setTouchedNew(true);
                }}
                onBlur={() => setTouchedNew(true)}
                aria-invalid={touchedNew && !passwordValid}
                aria-describedby={`${newPassId}-rules`}
              />
              <button
                type="button"
                className={styles.eyeBtn}
                aria-label="Press and hold to show password"
                title="Press and hold to show password"
                disabled={isLoading}
                {...makePressHandlers(setShowNew)}
              >
                {showNew ? <EyeOffIcon /> : <EyeIcon />}
              </button>
            </div>
 
            {/* Validation hints */}
            {(touchedNew || newPassword.length > 0) && (
              <ul
                id={`${newPassId}-rules`}
                className={styles.validationList}
                aria-label="Password requirements"
              >
                <li
                  className={`${styles.hint} ${
                    rules.minLength ? styles.hintPass : styles.hintFail
                  }`}
                >
                  8 characters minimum
                </li>
                <li
                  className={`${styles.hint} ${
                    rules.hasNumber ? styles.hintPass : styles.hintFail
                  }`}
                >
                  Must contain one number
                </li>
                <li
                  className={`${styles.hint} ${
                    rules.hasLetter ? styles.hintPass : styles.hintFail
                  }`}
                >
                  Must contain one letter
                </li>
              </ul>
            )}
 
            {/* Confirm New Password */}
            <label className={styles.label} htmlFor={confirmId}>
              Confirm New Password <span className={styles.required}>*</span>
            </label>
            <div className={styles.passwordWrap}>
              <input
                id={confirmId}
                className={`${styles.input} ${
                  confirmMismatch ? styles.inputError : ""
                }`}
                type={showConfirm ? "text" : "password"}
                autoComplete="new-password"
                placeholder="Re-enter new password"
                value={confirmPassword}
                disabled={isLoading}
                onChange={(e) => {
                  setConfirmPassword(e.target.value);
                  if (!touchedConfirm) setTouchedConfirm(true);
                }}
                onBlur={() => setTouchedConfirm(true)}
                aria-invalid={confirmMismatch}
                aria-describedby={confirmMismatch ? `${confirmId}-err` : undefined}
              />
              <button
                type="button"
                className={styles.eyeBtn}
                aria-label="Press and hold to show confirm password"
                title="Press and hold to show confirm password"
                disabled={isLoading}
                {...makePressHandlers(setShowConfirm)}
              >
                {showConfirm ? <EyeOffIcon /> : <EyeIcon />}
              </button>
            </div>
            {confirmMismatch && (
              <p id={`${confirmId}-err`} className={styles.fieldErrorText}>
                Passwords did not match.
              </p>
            )}
 
            {/* Actions */}
            <div className={styles.actions}>
              <button
                type="button"
                className={styles.cancelBtn}
                onClick={onCancel}
                disabled={isLoading}
              >
                Cancel
              </button>
              <button
                type="submit"
                className={styles.submitBtn}
                disabled={isLoading}
              >
                {isLoading ? "Resetting…" : "Reset Password"}
              </button>
            </div>
          </form>
        </main>
      </div>
    </div>
  );
}