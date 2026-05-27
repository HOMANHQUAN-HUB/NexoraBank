import type {
  InvestorAccountHeader,
  InvestmentRow,
  InvestorAccountDetail,
  AccountDetailPatchPayload,
  InvestmentsPatchPayload,
} from "../types/investorAccountMaintenance";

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

/* ── Backend shapes ─────────────────────────────────────────────────────────── */

interface BackendAccountHeader {
  investorAccountId: number;
  investorId: number;
  investorTitle: string | null;
  investorGivenName: string;
  investorSurname: string;
  productName: string;
  totalBalance: number;
  currency: string;
  status: "ACTIVE" | "INACTIVE";
}

interface BackendInvestmentRow {
  id: number;
  name: string;
  strategy: number;
  balance: number;
  units: number;
  price: number;
  priceDate: string;
}

interface BackendAccountDetail {
  fundId: number;
  fundName: string;
  productId: number;
  productName: string;
  productGroupId: number;
  productGroupName: string;
  creationDate: string;
  startDate: string;
}

/* ── Mappers ────────────────────────────────────────────────────────────────── */

function mapHeader(raw: BackendAccountHeader): InvestorAccountHeader {
  return {
    investorAccountId: String(raw.investorAccountId),
    investorId: String(raw.investorId),
    investorTitle: raw.investorTitle ?? null,
    investorGivenName: raw.investorGivenName,
    investorSurname: raw.investorSurname,
    productName: raw.productName,
    totalBalance: Number(raw.totalBalance ?? 0),
    currency: raw.currency ?? "AUD",
    status: raw.status,
  };
}

function mapInvestment(raw: BackendInvestmentRow): InvestmentRow {
  return {
    id: raw.id,
    name: raw.name,
    strategy: Number(raw.strategy ?? 0),
    balance: Number(raw.balance ?? 0),
    units: Number(raw.units ?? 0),
    price: Number(raw.price ?? 0),
    priceDate: raw.priceDate ?? "",
  };
}

function mapAccountDetail(raw: BackendAccountDetail): InvestorAccountDetail {
  return {
    fundId: raw.fundId,
    fundName: raw.fundName,
    productId: raw.productId,
    productName: raw.productName,
    productGroupId: raw.productGroupId,
    productGroupName: raw.productGroupName,
    creationDate: raw.creationDate ?? "",
    startDate: raw.startDate ?? "",
  };
}

/* ── Exported API functions ─────────────────────────────────────────────────── */

/** GET header info for the investor account (used to render the page header) */
export async function getInvestorAccountHeader(
  investorAccountId: string
): Promise<InvestorAccountHeader> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor-account/${investorAccountId}/header`,
    { headers: authHeader() }
  );
  return mapHeader(await handleResponse<BackendAccountHeader>(res));
}

/** GET /investor-account={id}/investments — Dashboard & Investments tabs */
export async function getInvestorAccountInvestments(
  investorAccountId: string
): Promise<InvestmentRow[]> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor-account/${investorAccountId}/investments`,
    { headers: authHeader() }
  );
  const raw = await handleResponse<BackendInvestmentRow[]>(res);
  return raw.map(mapInvestment);
}

/** GET /investor-account={id}/details — Account tab */
export async function getInvestorAccountDetail(
  investorAccountId: string
): Promise<InvestorAccountDetail> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor-account/${investorAccountId}/details`,
    { headers: authHeader() }
  );
  return mapAccountDetail(await handleResponse<BackendAccountDetail>(res));
}

/** PATCH /investor-account={id}/details — Save start date */
export async function patchInvestorAccountDetail(
  investorAccountId: string,
  payload: AccountDetailPatchPayload
): Promise<InvestorAccountDetail> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor-account/${investorAccountId}/details`,
    {
      method: "PATCH",
      headers: authHeader(),
      body: JSON.stringify(payload),
    }
  );
  return mapAccountDetail(await handleResponse<BackendAccountDetail>(res));
}

/** PATCH /investor-account={id}/investments — Save strategy values */
export async function patchInvestorAccountInvestments(
  investorAccountId: string,
  payload: InvestmentsPatchPayload
): Promise<InvestmentRow[]> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor-account/${investorAccountId}/investments`,
    {
      method: "PATCH",
      headers: authHeader(),
      body: JSON.stringify(payload),
    }
  );
  const raw = await handleResponse<BackendInvestmentRow[]>(res);
  return raw.map(mapInvestment);
}

/** Export investments to CSV */
export async function exportInvestmentAccountsCSV(
  investorAccountId: string,
  investments: InvestmentRow[],
  totalBalance: number
): Promise<void> {
  const header = "#,Investment,Strategy (%),Balance (AUD),Units,Price,Price Date";
  const rows = investments.map(
    (inv) =>
      `${inv.id},"${inv.name}",${inv.strategy.toFixed(6)},${inv.balance.toFixed(2)},` +
      `${inv.units.toFixed(6)},${inv.price.toFixed(6)},${inv.priceDate}`
  );
  const totalLine = `Totals,,,${totalBalance.toFixed(2)},${investments
    .reduce((s, i) => s + i.units, 0)
    .toFixed(6)},,`;

  const csv = [header, ...rows, totalLine].join("\n");
  const blob = new Blob(["\uFEFF" + csv], { type: "text/csv;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = `investor_account_${investorAccountId}_investments.csv`;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}

/** DELETE /investor-account/{id}/investments/{investmentId} */
export async function deleteInvestorAccountInvestment(
  investorAccountId: string,
  investmentId: number
): Promise<InvestmentRow[]> {
  const res = await fetch(
    `${API_BASE}/api/v1/customer/investor-account/${investorAccountId}/investments/${investmentId}`,
    { method: "DELETE", headers: authHeader() }
  );
  const raw = await handleResponse<BackendInvestmentRow[]>(res);
  return raw.map(mapInvestment);
}