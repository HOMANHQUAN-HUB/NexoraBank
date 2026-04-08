import { jwtDecode } from "jwt-decode";
 
type JwtPayload = {
  sub: string;        // username
  role: string;       // hoặc roles: string[]
  exp: number;        // expiry timestamp
  iat: number;
};
 
export function getToken(): string | null {
  return localStorage.getItem("token");
}
 
export function decodeToken(): JwtPayload | null {
  const token = getToken();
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
  return payload.exp * 1000 < Date.now(); // exp là giây, Date.now() là ms
}
 
export function getUserRole(): string | null {
  return decodeToken()?.role ?? null;
}
 
export function clearAuth() {
  localStorage.removeItem("token");
}