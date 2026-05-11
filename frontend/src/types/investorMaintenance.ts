// investorMaintenance.ts
export interface InvestorDetail {
  investorId: string;
  title: string | null;
  givenName: string;
  surname: string;
  gender: string;
  dateOfBirth: string;
  retirementAge: number;
  taxFileNumber: string;
  email: string;
  primaryPhone: string;
  mobile: string;
  secondaryPhone: string;
  preferredContactMethod: string;
  nextBestContactMethod: string;
  country: string;
  streetNumber: string;
  propertyName: string;
  streetName1: string;
  streetName2: string;
  townCity: string;
  district: string;
  postCode: string;
  status: "ACTIVE" | "INACTIVE";
  totalBalance: number;
  currency: string;
}

export interface AccountRow {
  accountId: number;
  product: string;
  productFullLabel: string;
  productType: string;
  status: "ACTIVE" | "INACTIVE";
  balance: number;
  uncollectedCharges: number;
  adviser: string;
}

export interface InvestorPatchPayload {
  title: string | null;
  givenName: string;
  surname: string;
  gender: string;
  dateOfBirth: string;
  retirementAge: number;
  taxFileNumber: string;
  email: string;
  primaryPhone: string;
  mobile: string;
  secondaryPhone: string | null;
  preferredContactMethod: string;
  nextBestContactMethod: string;
  country: string;
  streetNumber: string;
  propertyName: string | null;
  streetName1: string;
  streetName2: string | null;
  townCity: string;
  district: string;
  postCode: string;
}