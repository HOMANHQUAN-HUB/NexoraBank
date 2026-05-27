// ─── Investor Account Detail (for page header) ─────────────────────────────
export interface InvestorAccountHeader {
  investorAccountId: string;
  investorId: string;
  investorTitle: string | null;
  investorGivenName: string;
  investorSurname: string;
  productName: string;           // e.g. "SIPP"
  totalBalance: number;
  currency: string;
  status: "ACTIVE" | "INACTIVE";
}

// ─── Dashboard – Investments list ───────────────────────────────────────────
export interface InvestmentRow {
  id: number;
  name: string;
  strategy: number;              // e.g. 75.123456
  balance: number;
  units: number;
  price: number;
  priceDate: string;             // "yyyy-MM-dd"
}

// ─── Account – Details ───────────────────────────────────────────────────────
export interface InvestorAccountDetail {
  fundId: number;
  fundName: string;
  productId: number;
  productName: string;
  productGroupId: number;
  productGroupName: string;
  creationDate: string;          // "yyyy-MM-dd"
  startDate: string;             // "yyyy-MM-dd"
}

export interface AccountDetailPatchPayload {
  startDate: string;
}

// ─── Investments – Details (editable strategy) ──────────────────────────────
export interface InvestmentDetailRow extends InvestmentRow {
  // strategy is editable in this tab
}

export interface InvestmentsPatchPayload {
  investments: Array<{ id: number; strategy: number }>;
}