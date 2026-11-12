import type { InvestorSearchParams, InvestorSearchResponse } from "../types/investor";

export async function searchInvestors(
  params: InvestorSearchParams,
  page: number = 1,
  pageSize: number = 10
): Promise<InvestorSearchResponse> {
  const query = new URLSearchParams();
  if (params.investorId)    query.set("investorId",   params.investorId);
  if (params.investorName)  query.set("investorName", params.investorName);
  if (params.investorStatus && params.investorStatus !== "All")
                            query.set("status",        params.investorStatus.toUpperCase());
  if (params.investorAccountId) query.set("accountId", params.investorAccountId);
  if (params.dobFrom)       query.set("dobFrom",       params.dobFrom);
  if (params.dobTo)         query.set("dobTo",         params.dobTo);
  if (params.email)         query.set("email",         params.email);
  if (params.postcode)      query.set("postCode",      params.postcode);  // ← đổi key
  if (params.hasActiveAccountOnly) query.set("activeOnly", "true");       // ← đổi key
  query.set("page", String(page - 1));  // 0-based
  query.set("size", String(pageSize));

  const token = localStorage.getItem("accessToken");  // ← đổi key
  const res = await fetch(`${import.meta.env.VITE_API_BASE_URL}/customer/investor?${query.toString()}`, {  // ← đổi URL
    headers: { Authorization: `Bearer ${token}` },
    signal: AbortSignal.timeout(8000),
  });

  if (!res.ok) throw new Error(`API error: ${res.status}`);

  // Backend trả PageResponse, map về shape frontend cần
  const data = await res.json();
  return {
    content: data.content.map((item: BackendInvestor) => ({
      id:             String(item.id),
      investorName:   `${item.givenName} ${item.surname}`.trim(),
      status:         item.status,
      dateOfBirth:    item.dateOfBirth ?? "",
      postcode:       item.postCode ?? "",
      activeAccounts: item.activeAccountCount ?? 0,
      email:          item.email ?? "",
    })),
    totalElements: data.totalElements,
    totalPages:    data.totalPages,
    pageNumber:    page,
    pageSize,
  };
}

// Shape từ backend projection
type BackendInvestor = {
  id: number;
  givenName: string;
  surname: string;
  status: string;
  dateOfBirth: string | null;
  email: string | null;
  postCode: string | null;
  activeAccountCount: number;
};

export async function exportInvestorsCSV(
  params: InvestorSearchParams,
  totalElements: number
): Promise<void> {
  const token = localStorage.getItem("accessToken");
  const allRows: BackendInvestor[] = [];
  const pageSize = 100;
  const totalPages = Math.ceil(totalElements / pageSize);

  for (let p = 0; p < totalPages; p++) {
    const query = new URLSearchParams();
    if (params.investorId)        query.set("investorId",   params.investorId);
    if (params.investorName)      query.set("investorName", params.investorName);
    if (params.investorStatus && params.investorStatus !== "All")
                                  query.set("status",        params.investorStatus.toUpperCase());
    if (params.investorAccountId) query.set("accountId",    params.investorAccountId);
    if (params.dobFrom)           query.set("dobFrom",       params.dobFrom);
    if (params.dobTo)             query.set("dobTo",         params.dobTo);
    if (params.email)             query.set("email",         params.email);
    if (params.postcode)          query.set("postCode",      params.postcode);
    if (params.hasActiveAccountOnly) query.set("activeOnly", "true");
    query.set("page", String(p));
    query.set("size", String(pageSize));

    const res = await fetch(`${import.meta.env.VITE_API_BASE_URL}/customer/investor?${query.toString()}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) throw new Error("Export failed");
    const data = await res.json();
    allRows.push(...data.content);
  }

  // Format date từ yyyy-MM-dd → dd/MM/yyyy
  const formatDate = (d: string | null) => {
    if (!d) return "";
    const [y, m, day] = d.split("-");
    return `${day}/${m}/${y}`;
  };

  const header = "Investor Id,Investor Name,Status,Date of Birth,Postcode,Active Accounts,Email";
  const csvRows = allRows.map((i) =>
    `${i.id},"${i.givenName} ${i.surname}",${i.status === "ACTIVE" ? "Active" : "Inactive"},${formatDate(i.dateOfBirth)},${i.postCode ?? ""},${i.activeAccountCount},${i.email ?? ""}`
  );
  const csv = [header, ...csvRows].join("\n");
  const blob = new Blob(["\uFEFF" + csv], { type: "text/csv;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "investors.csv";
  a.click();
  URL.revokeObjectURL(url);
}