export type InvestorStatus = "Active" | "Inactive";

export interface Investor {
  id: string;
  investorName: string;
  status: InvestorStatus;
  dateOfBirth: string; // dd/MM/yyyy
  postcode: string;
  activeAccounts: number;
  email: string;
}

export interface InvestorSearchParams {
  investorId?: string;
  investorName?: string;
  investorStatus?: string;
  investorAccountId?: string;
  dobFrom?: string;
  dobTo?: string;
  hasActiveAccountOnly?: boolean;
  email?: string;
  postcode?: string;
}

export interface InvestorSearchResponse {
  content: Investor[];
  totalElements: number;
  totalPages: number;
  pageNumber: number;
  pageSize: number;
}