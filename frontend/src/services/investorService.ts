import type { Investor, InvestorSearchParams, InvestorSearchResponse } from "../types/investor";

// ── Mock data ─────────────────────────────────────────────────
const MOCK_INVESTORS: Investor[] = [
  { id: "1234567890", investorName: "Sponge Bob", status: "Active", dateOfBirth: "01/01/2001", postcode: "700000", activeAccounts: 2, email: "spongebob@gmail.com" },
  { id: "1234567900", investorName: "This is a very very long super long name", status: "Inactive", dateOfBirth: "01/01/2001", postcode: "700000", activeAccounts: 0, email: "patrickstar@gmail.com" },
  { id: "1234567901", investorName: "Patrick Star", status: "Active", dateOfBirth: "15/03/1985", postcode: "200000", activeAccounts: 3, email: "patrick@gmail.com" },
  { id: "1234567902", investorName: "Sandy Cheeks", status: "Active", dateOfBirth: "22/07/1990", postcode: "300000", activeAccounts: 1, email: "sandy@gmail.com" },
  { id: "1234567903", investorName: "Squidward Tentacles", status: "Inactive", dateOfBirth: "10/10/1975", postcode: "400000", activeAccounts: 0, email: "squidward@gmail.com" },
  { id: "1234567904", investorName: "Mr Krabs", status: "Active", dateOfBirth: "05/11/1942", postcode: "500000", activeAccounts: 5, email: "krabs@krabbypatty.com" },
  { id: "1234567905", investorName: "Gary the Snail", status: "Active", dateOfBirth: "01/01/2000", postcode: "700000", activeAccounts: 1, email: "gary@gmail.com" },
  { id: "1234567906", investorName: "Larry the Lobster", status: "Inactive", dateOfBirth: "14/02/1988", postcode: "600000", activeAccounts: 0, email: "larry@gym.com" },
  { id: "1234567907", investorName: "Mrs Puff", status: "Active", dateOfBirth: "30/06/1965", postcode: "100000", activeAccounts: 2, email: "mrspuff@school.com" },
  { id: "1234567908", investorName: "Plankton", status: "Inactive", dateOfBirth: "08/08/1968", postcode: "700001", activeAccounts: 0, email: "plankton@chumbucket.com" },
  { id: "1234567909", investorName: "Pearl Krabs", status: "Active", dateOfBirth: "20/09/2003", postcode: "500000", activeAccounts: 1, email: "pearl@gmail.com" },
  { id: "1234567910", investorName: "Mermaid Man", status: "Inactive", dateOfBirth: "01/01/1930", postcode: "800000", activeAccounts: 0, email: "mermaidman@retired.com" },
];

function applyFilters(investors: Investor[], params: InvestorSearchParams): Investor[] {
  return investors.filter((inv) => {
    if (params.investorId && !inv.id.includes(params.investorId)) return false;
    if (params.investorName && !inv.investorName.toLowerCase().includes(params.investorName.toLowerCase())) return false;
    if (params.investorStatus && params.investorStatus !== "All" && inv.status !== params.investorStatus) return false;
    if (params.investorAccountId) return false; // no account id in mock
    if (params.hasActiveAccountOnly && inv.activeAccounts === 0) return false;
    if (params.email && !inv.email.toLowerCase().includes(params.email.toLowerCase())) return false;
    if (params.postcode && !inv.postcode.includes(params.postcode)) return false;
    return true;
  });
}

// ── API call with fallback ────────────────────────────────────
export async function searchInvestors(
  params: InvestorSearchParams,
  page: number = 1,
  pageSize: number = 10
): Promise<InvestorSearchResponse> {
  try {
    const query = new URLSearchParams();
    if (params.investorId) query.set("investorId", params.investorId);
    if (params.investorName) query.set("investorName", params.investorName);
    if (params.investorStatus && params.investorStatus !== "All") query.set("status", params.investorStatus);
    if (params.investorAccountId) query.set("accountId", params.investorAccountId);
    if (params.dobFrom) query.set("dobFrom", params.dobFrom);
    if (params.dobTo) query.set("dobTo", params.dobTo);
    if (params.hasActiveAccountOnly) query.set("hasActiveAccountOnly", "true");
    if (params.email) query.set("email", params.email);
    if (params.postcode) query.set("postcode", params.postcode);
    query.set("page", String(page - 1));
    query.set("size", String(pageSize));

    const token = localStorage.getItem("token");
    const res = await fetch(`/investors/search?${query.toString()}`, {
      headers: { Authorization: `Bearer ${token}` },
      signal: AbortSignal.timeout(5000),
    });

    if (!res.ok) throw new Error("API error");
    return await res.json();
  } catch {
    // ── Fallback mock ─────────────────────────────────────────
    await new Promise((r) => setTimeout(r, 800));
    const filtered = applyFilters(MOCK_INVESTORS, params);
    const start = (page - 1) * pageSize;
    return {
      content: filtered.slice(start, start + pageSize),
      totalElements: filtered.length,
      totalPages: Math.ceil(filtered.length / pageSize),
      pageNumber: page,
      pageSize,
    };
  }
}

export async function exportInvestorsCSV(params: InvestorSearchParams): Promise<void> {
  try {
    const query = new URLSearchParams();
    if (params.investorId) query.set("investorId", params.investorId);
    if (params.investorName) query.set("investorName", params.investorName);
    if (params.investorStatus && params.investorStatus !== "All") query.set("status", params.investorStatus);
    if (params.hasActiveAccountOnly) query.set("hasActiveAccountOnly", "true");
    if (params.email) query.set("email", params.email);
    if (params.postcode) query.set("postcode", params.postcode);

    const token = localStorage.getItem("token");
    const res = await fetch(`/investors/export?${query.toString()}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) throw new Error("Export failed");

    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "investors.csv";
    a.click();
    URL.revokeObjectURL(url);
  } catch {
    // ── Fallback: generate CSV from mock ─────────────────────
    const filtered = applyFilters(MOCK_INVESTORS, params);
    const header = "Investor Id,Investor Name,Status,Date of Birth,Postcode,Active Accounts,Email";
    const rows = filtered.map((i) =>
      `${i.id},"${i.investorName}",${i.status},${i.dateOfBirth},${i.postcode},${i.activeAccounts},${i.email}`
    );
    const csv = [header, ...rows].join("\n");
    const blob = new Blob([csv], { type: "text/csv" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "investors.csv";
    a.click();
    URL.revokeObjectURL(url);
  }
}