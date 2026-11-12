export type InvestorStatus = "Active" | "Inactive";

export const DEFAULT_PARAMS: InvestorSearchParams = {
  investorId: "",
  investorName: "",
  investorStatus: "All",
  investorAccountId: "",
  dobFrom: "",
  dobTo: "",
  hasActiveAccountOnly: false,
  email: "",
  postcode: "",
};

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

export interface ProductNode {
  productId: number;
  productName: string;
  productShortCode: string;
  productType: "ACCUMULATION" | "PENSION";
  displayLabel: string;
}

export interface ProductGroupNode { 
  groupId: number; 
  groupName: string; 
  products: ProductNode[]; 
}

export interface ProductTreeResponse { 
  fundId: number; 
  fundName: string; 
  groups: ProductGroupNode[]; 
}

export interface InvestmentOption { 
  investmentId: number; 
  investmentName: string; 
  displayLabel: string; 
}

export interface ClientDetails {
  productId: number | null; 
  productLabel: string; 
  startDate: string;
  title: string; 
  givenNames: string; 
  surname: string; 
  gender: string;
  dateOfBirth: string; 
  retirementAge: string; 
  taxFileNumber: string;
  email: string; 
  primaryPhone: string; 
  preferredContactMethod: string;
  mobile: string; 
  secondaryPhone: string; 
  nextBestContactMethod: string;
  country: string; 
  streetNumber: string; 
  townCity: string;
  propertyName: string; 
  streetName1: string; 
  streetName2: string;
  district: string; 
  postCode: string;
}

export interface InvestmentRow {
  id: string; 
  investmentId: number | null; 
  investmentLabel: string; 
  strategyPct: string;
}

export interface ApplicationDetails { 
  addInvestments: boolean; 
  investments: InvestmentRow[]; 
}

export const DEFAULT_CLIENT: ClientDetails = {
  productId: null, 
  productLabel: "", 
  startDate: "",
  title: "", 
  givenNames: "", 
  surname: "", 
  gender: "",
  dateOfBirth: "", 
  retirementAge: "65", 
  taxFileNumber: "",
  email: "", 
  primaryPhone: "", 
  preferredContactMethod: "EMAIL",
  mobile: "", 
  secondaryPhone: "", 
  nextBestContactMethod: "MOBILE",
  country: "Australia", 
  streetNumber: "", 
  townCity: "",
  propertyName: "", 
  streetName1: "", 
  streetName2: "", 
  district: "", 
  postCode: "",
};

export const DEFAULT_APPLICATION: ApplicationDetails = {
  addInvestments: false,
  investments: [
    { 
      id: crypto.randomUUID(), 
      investmentId: null, 
      investmentLabel: "", 
      strategyPct: "" 
    }
  ],
};

export const CONTACT_METHOD_OPTIONS = [
  { value: "EMAIL",           label: "Email" },
  { value: "MOBILE",          label: "Mobile" },
  { value: "PRIMARY_PHONE",   label: "Primary Phone" },
  { value: "SECONDARY_PHONE", label: "Secondary Phone" },
];

export type ResultState = "idle" | "loading" | "done" | "empty";