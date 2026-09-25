export const FAIL_KEY = import.meta.env.VITE_FAIL_KEY;
export const LOCK_KEY = import.meta.env.VITE_LOCK_KEY;
export const MAX_ATTEMPTS = parseInt(import.meta.env.VITE_RATE_LIMIT_MAX_ATTEMPTS);
export const LOCK_MS = parseInt(import.meta.env.VITE_RATE_LIMIT_LOCK_MINUTES) * 60 * 1000;

export function getNow(): number {
  return Date.now();
}

export function getFailCount(): number {
  const n = Number(localStorage.getItem(FAIL_KEY));
  return Number.isFinite(n) ? n : 0;
}

export function setFailCount(n: number): void {
  localStorage.setItem(FAIL_KEY, String(n));
}

export function clearFailCount(): void {
  localStorage.removeItem(FAIL_KEY);
}

export function getLockUntil(): number | null {
  const n = Number(localStorage.getItem(LOCK_KEY));

  return Number.isFinite(n) && n > 0 ? n : null;
}

export function setLockUntil(timestamp: number): void {
  localStorage.setItem(LOCK_KEY, String(timestamp));
}

export function clearLock(): void {
  localStorage.removeItem(LOCK_KEY);
}