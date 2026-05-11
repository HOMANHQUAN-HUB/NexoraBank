// investorMaintenanceService.ts
import type { InvestorDetail, AccountRow, InvestorPatchPayload } from "../types/investorMaintenance";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

export async function getInvestorDetail(investorId: string): Promise<InvestorDetail> {
  const response = await fetch(`${API_BASE}/api/v1/customer/investor/${investorId}`);
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Failed to fetch investor detail");
  }
  const data = await response.json();
  return {
    ...data,
    dateOfBirth: data.dateOfBirth || "",
    retirementAge: data.retirementAge ?? 65,
    totalBalance: data.totalBalance ?? 0,
    currency: data.currency ?? "AUD",
  };
}

export async function getInvestorAccounts(investorId: string): Promise<AccountRow[]> {
  const response = await fetch(`${API_BASE}/api/v1/customer/investor/${investorId}/accounts`);
  if (!response.ok) {
    throw new Error("Failed to fetch investor accounts");
  }
  return response.json();
}

export async function patchInvestor(
  investorId: string,
  payload: InvestorPatchPayload
): Promise<InvestorDetail> {
  const response = await fetch(`${API_BASE}/api/v1/customer/investor/${investorId}`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Failed to update investor");
  }
  const data = await response.json();
  return {
    ...data,
    dateOfBirth: data.dateOfBirth || "",
    retirementAge: data.retirementAge ?? 65,
    totalBalance: data.totalBalance ?? 0,
    currency: data.currency ?? "AUD",
  };
}