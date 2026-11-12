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

export interface InvestmentRow {
  id: number;
  name: string;
  strategy: number;              // e.g. 75.123456
  balance: number;
  units: number;
  price: number;
  priceDate: string;             // "yyyy-MM-dd"
}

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

export interface InvestmentsPatchPayload {
  investments: Array<{ id: number; strategy: number }>;
}

export interface BackendAccountHeader {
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

export interface BackendInvestmentRow {
  id: number;
  name: string;
  strategy: number;
  balance: number;
  units: number;
  price: number;
  priceDate: string;
}

export interface BackendAccountDetail {
  fundId: number;
  fundName: string;
  productId: number;
  productName: string;
  productGroupId: number;
  productGroupName: string;
  creationDate: string;
  startDate: string;
}