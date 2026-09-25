import { jwtDecode } from "jwt-decode";

const ACCESS_TOKEN_KEY = "accessToken";
const REFRESH_TOKEN_KEY = "refreshToken";

export type JwtPayload = {
  sub: string;
  role: string;
  exp: number;
  iat: number;
};

export function saveTokens(
  accessToken: string,
  refreshToken: string
): void {
  localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
  localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
}

export function getAccessToken(): string | null {
  return localStorage.getItem(ACCESS_TOKEN_KEY);
}

export function getRefreshToken(): string | null {
  return localStorage.getItem(REFRESH_TOKEN_KEY);
}

export function decodeToken(): JwtPayload | null {
  const token = getAccessToken();
  if (!token) return null;
  try {
    return jwtDecode<JwtPayload>(token);
  } catch {
    return null;
  }
}

export function isTokenExpired(): boolean {
  const payload = decodeToken();
  if (!payload) return true;
  return payload.exp * 1000 <= Date.now();
}

export function getValidPayload(): JwtPayload | null {
  const payload = decodeToken();
  if (!payload) return null;
  if (payload.exp * 1000 <= Date.now()) {
    clearAuth();
    return null;
  }
  return payload;
}

export function getUserRole(): string | null {
  return getValidPayload()?.role ?? null;
}

export function clearAuth(): void {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
  localStorage.removeItem(REFRESH_TOKEN_KEY);
}