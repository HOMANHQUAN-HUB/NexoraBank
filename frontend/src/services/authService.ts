import { api } from "./apiClient";
import { clearAuth, getAccessToken } from "../utils/token";

export async function logout(): Promise<void> {
  const token = getAccessToken();
  clearAuth();
  if (token) {
    try {
      await api.post("/auth/logout", null, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
    } catch {
      // Ignore API logout failure
    }
  }
}