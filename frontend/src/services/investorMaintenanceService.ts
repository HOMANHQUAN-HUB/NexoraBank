import type {
  InvestorDetail,
  AccountRow,
  InvestorPatchPayload,
} from "../types/investorMaintenance";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

function authHeader(): HeadersInit {
  const token = localStorage.getItem("accessToken");
  return {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function handleResponse<T>(res: Response): Promise<T> {
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error((err as { message?: string }).message ?? `HTTP ${res.status}`);
  }
  return res.json() as Promise<T>;
}

/* ── Backend shape ──────────────────────────────────────────────── */
interface BackendInvestorDetail {
  investorId: number;
  title: string | null;
  givenName: string;
  surname: string;
  gender: string;
  dateOfBirth: string;       // "yyyy-MM-dd"
  retirementAge: number;
  taxFileNumber: string;
  email: string;
  primaryPhone: string;
  mobile: string;
  secondaryPhone: string | null;
  preferredContactMethod: string;
  nextBestContactMethod: string;
  streetNumber: string;
  propertyName: string | null;
  streetName1: string;
  streetName2: string | null;
  city: string;
  district: string;
  postCode: string;
  status: "ACTIVE" | "INACTIVE";
  totalBalance: number;
  currency: string;
}

interface BackendAccountRow {
  accountId: number;
  product: string;
  productFullLabel: string;
  productType: string;
  status: "ACTIVE" | "INACTIVE";
  balance: number;
  uncollectedCharges: number;
  adviser: string;
}

function mapInvestorDetail(raw: BackendInvestorDetail): InvestorDetail {
  return {
    investorId: String(raw.investorId),
    title: raw.title ?? null,
    givenName: raw.givenName,
    surname: raw.surname,
    gender: raw.gender,
    dateOfBirth: raw.dateOfBirth,
    retirementAge: raw.retirementAge,
    taxFileNumber: raw.taxFileNumber,

    email: raw.email ?? "",
    primaryPhone: raw.primaryPhone ?? "",
    mobile: raw.mobile ?? "",
    secondaryPhone: raw.secondaryPhone ?? "",

    preferredContactMethod: raw.preferredContactMethod,
    nextBestContactMethod: raw.nextBestContactMethod,

    streetNumber: raw.streetNumber,
    propertyName: raw.propertyName ?? "",
    streetName1: raw.streetName1,
    streetName2: raw.streetName2 ?? "",

    city: raw.city,

    district: raw.district,
    postCode: raw.postCode,

    status: raw.status,
    totalBalance: Number(raw.totalBalance ?? 0),
    currency: raw.currency ?? "AUD",
  };
}

function mapAccountRow(raw: BackendAccountRow): AccountRow {
  return {
    accountId: raw.accountId,
    product: raw.product,
    productFullLabel: raw.productFullLabel,
    productType: raw.productType,
    status: raw.status,
    balance: Number(raw.balance ?? 0),
    uncollectedCharges: Number(raw.uncollectedCharges ?? 0),
    adviser: raw.adviser,
  };
}

/* ─── Exported API functions ────────────────────────────────────── */

export async function getInvestorDetail(investorId: string): Promise<InvestorDetail> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor/${investorId}`,
    { headers: authHeader() }
  );
  return mapInvestorDetail(await handleResponse<BackendInvestorDetail>(res));
}

export async function getInvestorAccounts(investorId: string): Promise<AccountRow[]> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor/${investorId}/accounts`,
    { headers: authHeader() }
  );
  const raw = await handleResponse<BackendAccountRow[]>(res);
  return raw.map(mapAccountRow);
}

export async function patchInvestor(
  investorId: string,
  payload: InvestorPatchPayload
): Promise<InvestorDetail> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor/${investorId}`,
    {
      method: "PATCH",
      headers: authHeader(),
      body: JSON.stringify(payload),
    }
  );
  return mapInvestorDetail(await handleResponse<BackendInvestorDetail>(res));
}

export async function exportInvestorAccountsCSV(investorId: string): Promise<void> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor/${investorId}/accounts`,
    { headers: authHeader() }
  );

  const accounts = await handleResponse<BackendAccountRow[]>(res);

  const header = "Account ID,Product,Product Type,Status,Balance,Uncollected Charges,Adviser";

  const csvRows = accounts.map((acc) => 
    `${acc.accountId},"${acc.product}","${acc.productType}",${acc.status},${acc.balance.toFixed(2)},${acc.uncollectedCharges.toFixed(2)},"${acc.adviser}"`
  );

  const csv = [header, ...csvRows].join("\n");
  const blob = new Blob(["\uFEFF" + csv], { type: "text/csv;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = `investor_${investorId}_accounts.csv`;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}