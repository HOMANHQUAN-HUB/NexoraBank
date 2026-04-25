import { useState } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
import styles from "./AddNewInvestor.module.css";

// ── Types ───────────────────────────────────────────────────────
interface ClientDetails {
  // Product Details
  product: string;
  startDate: string;
  // Personal Details
  title: string;
  givenNames: string;
  surname: string;
  gender: string;
  dateOfBirth: string;
  retirementAge: string;
  taxFileNumber: string;
  // Contact Details
  email: string;
  primaryPhone: string;
  preferredContactMethod: string;
  mobile: string;
  secondaryPhone: string;
  nextBestContactMethod: string;
  // Address
  country: string;
  streetNumber: string;
  townCity: string;
  propertyName: string;
  streetName1: string;
  streetName2: string;
  district: string;
  postCode: string;
}

interface ApplicationDetails {
  accountName: string;
  accountType: string;
  investmentAmount: string;
  regularContribution: string;
  contributionFrequency: string;
  adviser: string;
  dealingMethod: string;
  distributionMethod: string;
  bankAccountName: string;
  bsb: string;
  accountNumber: string;
}

const DEFAULT_CLIENT: ClientDetails = {
  product: "", startDate: "",
  title: "", givenNames: "", surname: "",
  gender: "", dateOfBirth: "", retirementAge: "65", taxFileNumber: "",
  email: "", primaryPhone: "", preferredContactMethod: "Mail",
  mobile: "", secondaryPhone: "", nextBestContactMethod: "Mobile",
  country: "Australia", streetNumber: "", townCity: "",
  propertyName: "", streetName1: "", streetName2: "",
  district: "", postCode: "",
};

const DEFAULT_APPLICATION: ApplicationDetails = {
  accountName: "", accountType: "", investmentAmount: "",
  regularContribution: "", contributionFrequency: "Monthly",
  adviser: "", dealingMethod: "Online", distributionMethod: "Reinvest",
  bankAccountName: "", bsb: "", accountNumber: "",
};

// ── Step Indicator ──────────────────────────────────────────────
function StepIndicator({ step }: { step: number }) {
  const steps = [
    { n: 1, label: "Step 1", title: "Client Details" },
    { n: 2, label: "Step 2", title: "Application Details" },
    { n: 3, label: "Step 3", title: "Summary" },
  ];
  return (
    <div className={styles.stepper}>
      {steps.map((s) => {
        const done = step > s.n;
        const active = step === s.n;
        return (
          <div key={s.n} className={`${styles.stepItem} ${active ? styles.stepActive : ""} ${done ? styles.stepDone : ""}`}>
            <div className={styles.stepCircle}>
              {done ? (
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="3" strokeLinecap="round">
                  <polyline points="20 6 9 17 4 12" />
                </svg>
              ) : s.n}
            </div>
            <div className={styles.stepText}>
              <div className={styles.stepLabel}>{s.label}</div>
              <div className={styles.stepTitle}>{s.title}</div>
            </div>
          </div>
        );
      })}
    </div>
  );
}

// ── Section Card ────────────────────────────────────────────────
function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className={styles.section}>
      <div className={styles.sectionTitle}>{title}</div>
      <div className={styles.sectionBody}>{children}</div>
    </div>
  );
}

// ── Field helpers ───────────────────────────────────────────────
function Field({ label, required, children }: { label: string; required?: boolean; children: React.ReactNode }) {
  return (
    <div className={styles.fieldGroup}>
      <label className={styles.fieldLabel}>
        {label}{required && <span className={styles.required}> *</span>}
      </label>
      {children}
    </div>
  );
}

const inputClass = styles.input;
const selectWrap = styles.selectWrap;
const selectClass = styles.select;

function SelectField({ value, onChange, options, placeholder }: {
  value: string; onChange: (v: string) => void; options: string[]; placeholder?: string;
}) {
  return (
    <div className={selectWrap}>
      <select className={selectClass} value={value} onChange={(e) => onChange(e.target.value)}>
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((o) => <option key={o} value={o}>{o}</option>)}
      </select>
      <svg className={styles.selectChevron} width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
        <polyline points="6 9 12 15 18 9" />
      </svg>
    </div>
  );
}

// ── Step 1: Client Details ──────────────────────────────────────
function Step1({ data, onChange }: { data: ClientDetails; onChange: (patch: Partial<ClientDetails>) => void }) {
  const [showTfn, setShowTfn] = useState(false);

  return (
    <>
      <Section title="Product Details">
        <div className={styles.grid3}>
          <Field label="Product" required>
            <div className={styles.searchInputWrap}>
              <input
                className={inputClass}
                placeholder="Fund Name / Product Group Name / Product Name"
                value={data.product}
                onChange={(e) => onChange({ product: e.target.value })}
              />
              <svg className={styles.searchIcon} width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                <circle cx="11" cy="11" r="8" /><line x1="21" y1="21" x2="16.65" y2="16.65" />
              </svg>
            </div>
          </Field>
          <Field label="Start Date" required>
            <div className={styles.dateInputWrap}>
              <input type="date" className={inputClass} value={data.startDate} onChange={(e) => onChange({ startDate: e.target.value })} />
            </div>
          </Field>
        </div>
      </Section>

      <Section title="Personal Details">
        <div className={styles.grid3}>
          <Field label="Title">
            <SelectField value={data.title} onChange={(v) => onChange({ title: v })} options={["Mr", "Mrs", "Ms", "Miss", "Dr", "Prof"]} placeholder="Select" />
          </Field>
          <Field label="Given Names" required>
            <input className={inputClass} value={data.givenNames} onChange={(e) => onChange({ givenNames: e.target.value })} />
          </Field>
          <Field label="Surname" required>
            <input className={inputClass} value={data.surname} onChange={(e) => onChange({ surname: e.target.value })} />
          </Field>

          <Field label="Gender" required>
            <SelectField value={data.gender} onChange={(v) => onChange({ gender: v })} options={["Male", "Female", "Non-binary", "Prefer not to say"]} placeholder="Select" />
          </Field>
          <Field label="Date of Birth" required>
            <input type="date" className={inputClass} value={data.dateOfBirth} onChange={(e) => onChange({ dateOfBirth: e.target.value })} />
          </Field>
          <Field label="Retirement Age">
            <input className={inputClass} value={data.retirementAge} onChange={(e) => onChange({ retirementAge: e.target.value })} />
          </Field>

          <Field label="Tax File Number" required>
            <div className={styles.tfnWrap}>
              <input
                className={inputClass}
                type={showTfn ? "text" : "password"}
                value={data.taxFileNumber}
                onChange={(e) => onChange({ taxFileNumber: e.target.value })}
                placeholder="•••••••••"
              />
              <button type="button" className={styles.tfnToggle} onClick={() => setShowTfn((v) => !v)}>
                {showTfn ? (
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                    <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94" />
                    <path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19" />
                    <line x1="1" y1="1" x2="23" y2="23" />
                  </svg>
                ) : (
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                    <circle cx="12" cy="12" r="3" />
                  </svg>
                )}
              </button>
            </div>
          </Field>
        </div>
      </Section>

      <Section title="Contact Details">
        <div className={styles.grid3}>
          <Field label="Email">
            <input className={inputClass} type="email" value={data.email} onChange={(e) => onChange({ email: e.target.value })} />
          </Field>
          <Field label="Primary/Home Phone">
            <input className={inputClass} type="tel" value={data.primaryPhone} onChange={(e) => onChange({ primaryPhone: e.target.value })} />
          </Field>
          <Field label="Preferred Contact Method">
            <SelectField value={data.preferredContactMethod} onChange={(v) => onChange({ preferredContactMethod: v })} options={["Mail", "Email", "Phone", "Mobile"]} />
          </Field>

          <Field label="Mobile">
            <input className={inputClass} type="tel" value={data.mobile} onChange={(e) => onChange({ mobile: e.target.value })} />
          </Field>
          <Field label="Secondary/Work Phone">
            <input className={inputClass} type="tel" value={data.secondaryPhone} onChange={(e) => onChange({ secondaryPhone: e.target.value })} />
          </Field>
          <Field label="Next Best Contact Method">
            <SelectField value={data.nextBestContactMethod} onChange={(v) => onChange({ nextBestContactMethod: v })} options={["Mobile", "Email", "Phone", "Mail"]} />
          </Field>
        </div>
      </Section>

      <Section title="Address">
        <div className={styles.grid3}>
          <Field label="Country">
            <input className={inputClass} value={data.country} onChange={(e) => onChange({ country: e.target.value })} />
          </Field>
          <Field label="Street Number" required>
            <input className={inputClass} value={data.streetNumber} onChange={(e) => onChange({ streetNumber: e.target.value })} />
          </Field>
          <Field label="Town / City" required>
            <input className={inputClass} value={data.townCity} onChange={(e) => onChange({ townCity: e.target.value })} />
          </Field>

          <Field label="Property Name">
            <input className={inputClass} value={data.propertyName} onChange={(e) => onChange({ propertyName: e.target.value })} />
          </Field>
          <Field label="Street Name 1" required>
            <input className={inputClass} value={data.streetName1} onChange={(e) => onChange({ streetName1: e.target.value })} />
          </Field>
          <Field label="Street Name 2">
            <input className={inputClass} value={data.streetName2} onChange={(e) => onChange({ streetName2: e.target.value })} />
          </Field>

          <Field label="District" required>
            <input className={inputClass} value={data.district} onChange={(e) => onChange({ district: e.target.value })} />
          </Field>
          <Field label="Post Code" required>
            <input className={inputClass} value={data.postCode} onChange={(e) => onChange({ postCode: e.target.value })} />
          </Field>
        </div>
      </Section>
    </>
  );
}

// ── Step 2: Application Details ─────────────────────────────────
function Step2({ data, onChange }: { data: ApplicationDetails; onChange: (patch: Partial<ApplicationDetails>) => void }) {
  return (
    <>
      <Section title="Account Details">
        <div className={styles.grid3}>
          <Field label="Account Name" required>
            <input className={inputClass} value={data.accountName} onChange={(e) => onChange({ accountName: e.target.value })} />
          </Field>
          <Field label="Account Type" required>
            <SelectField value={data.accountType} onChange={(v) => onChange({ accountType: v })} options={["Individual", "Joint", "Company", "Trust"]} placeholder="Select" />
          </Field>
          <Field label="Investment Amount" required>
            <div className={styles.prefixInputWrap}>
              <span className={styles.inputPrefix}>$</span>
              <input className={`${inputClass} ${styles.inputWithPrefix}`} value={data.investmentAmount} onChange={(e) => onChange({ investmentAmount: e.target.value })} placeholder="0.00" />
            </div>
          </Field>

          <Field label="Regular Contribution">
            <div className={styles.prefixInputWrap}>
              <span className={styles.inputPrefix}>$</span>
              <input className={`${inputClass} ${styles.inputWithPrefix}`} value={data.regularContribution} onChange={(e) => onChange({ regularContribution: e.target.value })} placeholder="0.00" />
            </div>
          </Field>
          <Field label="Contribution Frequency">
            <SelectField value={data.contributionFrequency} onChange={(v) => onChange({ contributionFrequency: v })} options={["Weekly", "Fortnightly", "Monthly", "Quarterly", "Annually"]} />
          </Field>
          <Field label="Dealing Method">
            <SelectField value={data.dealingMethod} onChange={(v) => onChange({ dealingMethod: v })} options={["Online", "Phone", "Mail", "In Person"]} />
          </Field>

          <Field label="Adviser">
            <input className={inputClass} value={data.adviser} onChange={(e) => onChange({ adviser: e.target.value })} placeholder="Search adviser..." />
          </Field>
          <Field label="Distribution Method">
            <SelectField value={data.distributionMethod} onChange={(v) => onChange({ distributionMethod: v })} options={["Reinvest", "Cash", "Direct Credit"]} />
          </Field>
        </div>
      </Section>

      <Section title="Bank Account Details">
        <div className={styles.grid3}>
          <Field label="Account Name" required>
            <input className={inputClass} value={data.bankAccountName} onChange={(e) => onChange({ bankAccountName: e.target.value })} />
          </Field>
          <Field label="BSB" required>
            <input className={inputClass} value={data.bsb} onChange={(e) => onChange({ bsb: e.target.value })} placeholder="000-000" maxLength={7} />
          </Field>
          <Field label="Account Number" required>
            <input className={inputClass} value={data.accountNumber} onChange={(e) => onChange({ accountNumber: e.target.value })} />
          </Field>
        </div>
      </Section>
    </>
  );
}

// ── Step 3: Summary ─────────────────────────────────────────────
function Step3({ client, application }: { client: ClientDetails; application: ApplicationDetails }) {
  const Row = ({ label, value }: { label: string; value: string }) => (
    <div className={styles.summaryRow}>
      <span className={styles.summaryLabel}>{label}</span>
      <span className={styles.summaryValue}>{value || <span className={styles.summaryEmpty}>—</span>}</span>
    </div>
  );

  return (
    <>
      <Section title="Client Details Summary">
        <div className={styles.summaryGrid}>
          <Row label="Product" value={client.product} />
          <Row label="Start Date" value={client.startDate} />
          <Row label="Full Name" value={`${client.title} ${client.givenNames} ${client.surname}`.trim()} />
          <Row label="Gender" value={client.gender} />
          <Row label="Date of Birth" value={client.dateOfBirth} />
          <Row label="Retirement Age" value={client.retirementAge} />
          <Row label="Email" value={client.email} />
          <Row label="Mobile" value={client.mobile} />
          <Row label="Primary Phone" value={client.primaryPhone} />
          <Row label="Preferred Contact" value={client.preferredContactMethod} />
          <Row label="Address" value={[client.streetNumber, client.streetName1, client.townCity, client.district, client.postCode, client.country].filter(Boolean).join(", ")} />
        </div>
      </Section>

      <Section title="Application Details Summary">
        <div className={styles.summaryGrid}>
          <Row label="Account Name" value={application.accountName} />
          <Row label="Account Type" value={application.accountType} />
          <Row label="Investment Amount" value={application.investmentAmount ? `$${application.investmentAmount}` : ""} />
          <Row label="Regular Contribution" value={application.regularContribution ? `$${application.regularContribution}` : ""} />
          <Row label="Contribution Frequency" value={application.contributionFrequency} />
          <Row label="Dealing Method" value={application.dealingMethod} />
          <Row label="Distribution Method" value={application.distributionMethod} />
          <Row label="Bank Account Name" value={application.bankAccountName} />
          <Row label="BSB" value={application.bsb} />
          <Row label="Account Number" value={application.accountNumber} />
        </div>
      </Section>
    </>
  );
}

// ── Main Page ───────────────────────────────────────────────────
export default function AddNewInvestorPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const initState = location.state as { productType?: string; investorType?: string } | null;

  const [menuOpen, setMenuOpen] = useState(false);
  const [step, setStep] = useState(1);
  const [client, setClient] = useState<ClientDetails>(DEFAULT_CLIENT);
  const [application, setApplication] = useState<ApplicationDetails>(DEFAULT_APPLICATION);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async () => {
    setSubmitting(true);
    // TODO: call API
    await new Promise((r) => setTimeout(r, 1200));
    setSubmitting(false);
    navigate("/investors");
  };

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden" }}>
      <Sidebar onOpenMenu={() => setMenuOpen(true)} />

      <div className={styles.page}>
        {/* Header */}
        <div className={styles.header}>
          <div className={styles.breadcrumb}>
            <a onClick={() => navigate("/dashboard")} style={{ cursor: "pointer" }}>Home</a>
            {" / "}
            <a onClick={() => navigate("/investors")} style={{ cursor: "pointer" }}>Investors</a>
            {" / "}
            <span>Add New Investor</span>
          </div>
          <div className={styles.headerRow}>
            <h1 className={styles.pageTitle}>Add New Investor</h1>
            <button className={styles.btnCancel} onClick={() => navigate("/investors")}>Cancel</button>
          </div>
        </div>

        {/* Body: stepper + content */}
        <div className={styles.body}>
          {/* Left stepper */}
          <div className={styles.stepperCol}>
            <StepIndicator step={step} />
          </div>

          {/* Right form */}
          <div className={styles.formCol}>
            <div className={styles.formScroll}>
              {step === 1 && (
                <Step1 data={client} onChange={(p) => setClient((c) => ({ ...c, ...p }))} />
              )}
              {step === 2 && (
                <Step2 data={application} onChange={(p) => setApplication((a) => ({ ...a, ...p }))} />
              )}
              {step === 3 && (
                <Step3 client={client} application={application} />
              )}

              {/* Footer actions */}
              <div className={styles.formActions}>
                <button className={styles.btnOutline} onClick={() => navigate("/investors")}>Cancel</button>
                <div style={{ display: "flex", gap: 10 }}>
                  {step > 1 && (
                    <button className={styles.btnOutline} onClick={() => setStep((s) => s - 1)}>Back</button>
                  )}
                  {step < 3 ? (
                    <button className={styles.btnPrimary} onClick={() => setStep((s) => s + 1)}>Next</button>
                  ) : (
                    <button className={styles.btnPrimary} onClick={handleSubmit} disabled={submitting}>
                      {submitting ? "Submitting..." : "Submit"}
                    </button>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <MenuOverlay visible={menuOpen} onClose={() => setMenuOpen(false)} />
    </div>
  );
}