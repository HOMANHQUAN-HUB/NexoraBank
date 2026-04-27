/*
import { useState, useCallback, forwardRef } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
import styles from "./AddNewInvestor.module.css";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";

function strToDate(s: string): Date | null {
  if (!s) return null;
  const [y, m, d] = s.split("-").map(Number);
  return new Date(y, m - 1, d);
}

function dateToStr(d: Date | null): string {
  if (!d) return "";
  const yyyy = d.getFullYear();
  const mm = String(d.getMonth() + 1).padStart(2, "0");
  const dd = String(d.getDate()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd}`;
}

const CALENDAR_ICON = (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <rect x="3" y="4" width="18" height="18" rx="2" />
    <line x1="16" y1="2" x2="16" y2="6" />
    <line x1="8" y1="2" x2="8" y2="6" />
    <line x1="3" y1="10" x2="21" y2="10" />
  </svg>
);

// Tạo component wrapper dùng forwardRef (bắt buộc với DatePicker)
const DateInput = forwardRef<HTMLInputElement, React.InputHTMLAttributes<HTMLInputElement> & { hasError?: boolean }>(
  ({ hasError, ...props }, ref) => (
    <div className={styles.dateInputWrap}>
      <input
        ref={ref}
        {...props}
        className={`${styles.input} ${hasError ? styles.inputError : ""}`}
      />
      <span className={styles.calIcon}>{CALENDAR_ICON}</span>
    </div>
  )
);

// ─── Types ────────────────────────────────────────────────────────────────────
interface ClientDetails {
  product: string;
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

interface InvestmentRow {
  id: string;
  investment: string;
  strategyPct: string;
}

interface ApplicationDetails {
  addInvestments: boolean;
  investments: InvestmentRow[];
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
  addInvestments: false,
  investments: [{ id: crypto.randomUUID(), investment: "", strategyPct: "" }],
};

// ─── Helpers ──────────────────────────────────────────────────────────────────
function fmtPct(val: string): string {
  const n = parseFloat(val);
  if (isNaN(n)) return "";
  return n.toFixed(6) + "%";
}

function sumPct(rows: InvestmentRow[]): number {
  return rows.reduce((acc, r) => {
    const n = parseFloat(r.strategyPct);
    return acc + (isNaN(n) ? 0 : n);
  }, 0);
}

// ─── Unsaved changes dialog ───────────────────────────────────────────────────
function UnsavedDialog({ onStay, onDiscard }: { onStay: () => void; onDiscard: () => void }) {
  return (
    <div className={styles.dialogOverlay}>
      <div className={styles.dialogBox}>
        <h3 className={styles.dialogTitle}>Unsaved changes</h3>
        <p className={styles.dialogMsg}>Any unsaved changes will be lost.</p>
        <p className={styles.dialogMsg}>Are you sure you want to cancel?</p>
        <div className={styles.dialogActions}>
          <button className={styles.btnOutline} onClick={onStay}>Stay on Page</button>
          <button className={styles.btnPrimary} onClick={onDiscard}>Discard changes</button>
        </div>
      </div>
    </div>
  );
}

// ─── Step Indicator ───────────────────────────────────────────────────────────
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
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="3" strokeLinecap="round">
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

// ─── Section wrapper ──────────────────────────────────────────────────────────
function Section({ title, children, headerRight }: { title: string; children: React.ReactNode; headerRight?: React.ReactNode }) {
  return (
    <div className={styles.section}>
      <div className={styles.sectionHeader}>
        <span className={styles.sectionTitle}>{title}</span>
        {headerRight}
      </div>
      <div className={styles.sectionBody}>{children}</div>
    </div>
  );
}

function Field({ label, required, children }: { label: string; required?: boolean; children: React.ReactNode }) {
  return (
    <div className={styles.fieldGroup}>
      <label className={styles.fieldLabel}>{label}{required && <span className={styles.required}> *</span>}</label>
      {children}
    </div>
  );
}

function SelectField({ value, onChange, options, placeholder }: {
  value: string; onChange: (v: string) => void; options: string[]; placeholder?: string;
}) {
  return (
    <div className={styles.selectWrap}>
      <select className={styles.select} value={value} onChange={(e) => onChange(e.target.value)}>
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((o) => <option key={o} value={o}>{o}</option>)}
      </select>
      <svg className={styles.selectChevron} width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
        <polyline points="6 9 12 15 18 9" />
      </svg>
    </div>
  );
}

// ─── Step 1: Client Details ───────────────────────────────────────────────────
function Step1({ data, onChange }: { data: ClientDetails; onChange: (p: Partial<ClientDetails>) => void }) {
  const [showTfn, setShowTfn] = useState(false);
  const [touched, setTouched] = useState<Record<string, boolean>>({});

  const blur = (field: string) => setTouched((t) => ({ ...t, [field]: true }));
  const err = (field: string, val: string) => touched[field] && !val;

  return (
    <>
      <Section title="Product Details">
        <div className={styles.grid2}>
          <Field label="Product" required>
            <div className={styles.searchInputWrap}>
              <input
                className={`${styles.input} ${err("product", data.product) ? styles.inputError : ""}`}
                placeholder="Fund Name / Product Group Name / Product Name"
                value={data.product}
                onChange={(e) => onChange({ product: e.target.value })}
                onBlur={() => blur("product")}
              />
              <svg className={styles.searchIcon} width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                <circle cx="11" cy="11" r="8" /><line x1="21" y1="21" x2="16.65" y2="16.65" />
              </svg>
            </div>
            {err("product", data.product) && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
          <Field label="Start Date" required>
            <DatePicker
              selected={strToDate(data.startDate)}
              onChange={(date: Date | null) => onChange({ startDate: dateToStr(date) })}
              dateFormat="dd/MM/yyyy"
              placeholderText="dd/MM/yyyy"
              showMonthDropdown
              showYearDropdown
              dropdownMode="select"
              minDate={new Date("1900-01-01")}
              maxDate={new Date()}
              popperPlacement="bottom-start"
              className={`${styles.input} ${err("startDate", data.startDate) ? styles.inputError : ""}`}
              onBlur={() => blur("startDate")}
              customInput={<DateInput hasError={err("startDate", data.startDate)} />}
            />
            {err("startDate", data.startDate) && (
              <span className={styles.fieldError}>This field is required.</span>
            )}
          </Field>
        </div>
      </Section>

      <Section title="Personal Details">
        <div className={styles.grid3}>
          <Field label="Title">
            <SelectField value={data.title} onChange={(v) => onChange({ title: v })} options={["Mr", "Mrs", "Ms", "Miss", "Dr", "Prof"]} placeholder="Select" />
          </Field>
          <Field label="Given Names" required>
            <input className={`${styles.input} ${err("givenNames", data.givenNames) ? styles.inputError : ""}`} value={data.givenNames}
              onChange={(e) => onChange({ givenNames: e.target.value })} onBlur={() => blur("givenNames")} />
            {err("givenNames", data.givenNames) && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
          <Field label="Surname" required>
            <input className={`${styles.input} ${err("surname", data.surname) ? styles.inputError : ""}`} value={data.surname}
              onChange={(e) => onChange({ surname: e.target.value })} onBlur={() => blur("surname")} />
            {err("surname", data.surname) && <span className={styles.fieldError}>This field is required.</span>}
          </Field>

          <Field label="Gender" required>
            <SelectField value={data.gender} onChange={(v) => onChange({ gender: v })} options={["Male", "Female"]} placeholder="Select" />
          </Field>
          <Field label="Date of Birth" required>
            <DatePicker
              selected={strToDate(data.dateOfBirth)}
              onChange={(date: Date | null) => onChange({ dateOfBirth: dateToStr(date) })}
              dateFormat="dd/MM/yyyy"
              placeholderText="dd/MM/yyyy"
              showMonthDropdown
              showYearDropdown
              dropdownMode="select"
              yearDropdownItemNumber={100}
              scrollableYearDropdown
              minDate={new Date("1900-01-01")}
              maxDate={new Date()}
              popperPlacement="bottom-start"
              className={`${styles.input} ${err("dateOfBirth", data.dateOfBirth) ? styles.inputError : ""}`}
              onBlur={() => blur("dateOfBirth")}
              customInput={<DateInput hasError={err("dateOfBirth", data.dateOfBirth)} />}
            />
            {err("dateOfBirth", data.dateOfBirth) && (
              <span className={styles.fieldError}>This field is required.</span>
            )}
          </Field>
          <Field label="Retirement Age">
            <input className={styles.input} value={data.retirementAge} onChange={(e) => onChange({ retirementAge: e.target.value })} />
          </Field>

          <Field label="Tax File Number" required>
            <div className={styles.tfnWrap}>
              <input className={`${styles.input} ${err("taxFileNumber", data.taxFileNumber) ? styles.inputError : ""}`}
                type={showTfn ? "text" : "password"} value={data.taxFileNumber}
                onChange={(e) => onChange({ taxFileNumber: e.target.value })} onBlur={() => blur("taxFileNumber")} placeholder="*********" />
              <button type="button" className={styles.tfnToggle} onClick={() => setShowTfn((v) => !v)}>
                {showTfn
                  ? <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94" /><path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19" /><line x1="1" y1="1" x2="23" y2="23" /></svg>
                  : <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" /><circle cx="12" cy="12" r="3" /></svg>
                }
              </button>
            </div>
            {err("taxFileNumber", data.taxFileNumber) && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
        </div>
      </Section>

      <Section title="Contact Details">
        <div className={styles.grid3}>
          <Field label="Email">
            <input className={styles.input} type="email" value={data.email} onChange={(e) => onChange({ email: e.target.value })} />
          </Field>
          <Field label="Primary/Home Phone">
            <input className={styles.input} type="tel" value={data.primaryPhone} onChange={(e) => onChange({ primaryPhone: e.target.value })} />
          </Field>
          <Field label="Preferred Contact Method">
            <SelectField value={data.preferredContactMethod} onChange={(v) => onChange({ preferredContactMethod: v })} options={["Email", "Phone", "Primary Phone", "Secondary Phone"]} />
          </Field>
          <Field label="Mobile">
            <input className={styles.input} type="tel" value={data.mobile} onChange={(e) => onChange({ mobile: e.target.value })} />
          </Field>
          <Field label="Secondary/Work Phone">
            <input className={styles.input} type="tel" value={data.secondaryPhone} onChange={(e) => onChange({ secondaryPhone: e.target.value })} />
          </Field>
          <Field label="Next Best Contact Method">
            <SelectField value={data.nextBestContactMethod} onChange={(v) => onChange({ nextBestContactMethod: v })} options={["Email", "Phone", "Primary Phone", "Secondary Phone"]} />
          </Field>
        </div>
      </Section>

      <Section title="Address">
        <div className={styles.grid3}>
          <Field label="Country">
            <input className={styles.input} value={data.country} onChange={(e) => onChange({ country: e.target.value })} />
          </Field>
          <Field label="Street Number" required>
            <input className={styles.input} value={data.streetNumber} onChange={(e) => onChange({ streetNumber: e.target.value })} />
          </Field>
          <Field label="Town / City" required>
            <input className={styles.input} value={data.townCity} onChange={(e) => onChange({ townCity: e.target.value })} />
          </Field>
          <Field label="Property Name">
            <input className={styles.input} value={data.propertyName} onChange={(e) => onChange({ propertyName: e.target.value })} />
          </Field>
          <Field label="Street Name 1" required>
            <input className={styles.input} value={data.streetName1} onChange={(e) => onChange({ streetName1: e.target.value })} />
          </Field>
          <Field label="Street Name 2">
            <input className={styles.input} value={data.streetName2} onChange={(e) => onChange({ streetName2: e.target.value })} />
          </Field>
          <Field label="District" required>
            <input className={styles.input} value={data.district} onChange={(e) => onChange({ district: e.target.value })} />
          </Field>
          <Field label="Post Code" required>
            <input className={styles.input} value={data.postCode} onChange={(e) => onChange({ postCode: e.target.value })} />
          </Field>
        </div>
      </Section>
    </>
  );
}

// ─── Step 2: Application Details (Investments) ────────────────────────────────
function Step2({ data, onChange }: { data: ApplicationDetails; onChange: (p: Partial<ApplicationDetails>) => void }) {
  const [submitAttempted, setSubmitAttempted] = useState(false);
  const total = sumPct(data.investments);
  const totalOk = Math.abs(total - 100) < 0.000001;

  const addRow = () => {
    onChange({
      investments: [
        { id: crypto.randomUUID(), investment: "", strategyPct: "" },
        ...data.investments,
      ],
    });
  };

  const removeRow = (id: string) => {
    if (data.investments.length <= 1) return;
    onChange({ investments: data.investments.filter((r) => r.id !== id) });
  };

  const updateRow = (id: string, patch: Partial<InvestmentRow>) => {
    onChange({ investments: data.investments.map((r) => r.id === id ? { ...r, ...patch } : r) });
  };

  return (
    <>
      <Section title="Investments">
        <label className={styles.checkboxLabel}>
          <input
            type="checkbox"
            className={styles.checkbox}
            checked={data.addInvestments}
            onChange={(e) => onChange({ addInvestments: e.target.checked })}
          />
          Add investments
        </label>
      </Section>

      {data.addInvestments && (
        <Section
          title="Investment Selection"
          headerRight={
            <button className={styles.btnAddNew} onClick={addRow}>
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
                <line x1="12" y1="5" x2="12" y2="19" /><line x1="5" y1="12" x2="19" y2="12" />
              </svg>
              Add New
            </button>
          }
        >
          <div className={styles.investHeader}>
            <span className={styles.investColLabel}>Investment <span className={styles.required}>*</span></span>
            <span className={styles.investColLabel}>Investment Strategy % <span className={styles.required}>*</span></span>
            <span style={{ width: 32 }} />
          </div>

          <div className={styles.investRows}>
            {data.investments.map((row, idx) => {
              const invErr = submitAttempted && !row.investment;
              const pctErr = submitAttempted && !row.strategyPct;
              return (
                <div key={row.id} className={styles.investRow}>
                  <div className={styles.searchInputWrap}>
                    <input
                      className={`${styles.input} ${invErr ? styles.inputError : ""}`}
                      placeholder="Enter investment Id or name"
                      value={row.investment}
                      onChange={(e) => updateRow(row.id, { investment: e.target.value })}
                    />
                    <svg className={styles.searchIcon} width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                      <circle cx="11" cy="11" r="8" /><line x1="21" y1="21" x2="16.65" y2="16.65" />
                    </svg>
                    {invErr && <span className={styles.fieldError}>This field is required.</span>}
                  </div>

                  <div>
                    <input
                      className={`${styles.input} ${(!totalOk && row.strategyPct) || pctErr ? styles.inputError : ""}`}
                      placeholder="0.000000%"
                      value={row.strategyPct}
                      onChange={(e) => {
                        const raw = e.target.value.replace("%", "");
                        updateRow(row.id, { strategyPct: raw });
                      }}
                      onBlur={(e) => {
                        const n = parseFloat(e.target.value);
                        if (!isNaN(n)) updateRow(row.id, { strategyPct: n.toFixed(6) });
                      }}
                    />
                    {pctErr && <span className={styles.fieldError}>This field is required.</span>}
                  </div>

                  <button
                    className={styles.btnDelete}
                    onClick={() => removeRow(row.id)}
                    disabled={data.investments.length === 1}
                    title="Remove"
                  >
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                      <polyline points="3 6 5 6 21 6" />
                      <path d="M19 6l-1 14H6L5 6" />
                      <path d="M10 11v6M14 11v6" />
                      <path d="M9 6V4h6v2" />
                    </svg>
                  </button>
                </div>
              );
            })}
          </div>

          <div className={styles.investTotal}>
            <span className={`${styles.totalValue} ${!totalOk && total > 0 ? styles.totalError : ""}`}>
              {total.toFixed(6)}%
            </span>
            {!totalOk && total > 0 && (
              <span className={styles.totalErrorMsg}>The total of all investment strategies must equal 100%.</span>
            )}
          </div>
        </Section>
      )}
    </>
  );
}

// ─── Step 3: Summary ──────────────────────────────────────────────────────────
function Step3({ client }: { client: ClientDetails }) {
  const fields = [
    { label: "Product",        value: client.product },
    { label: "Given Names",    value: client.givenNames },
    { label: "Surname",        value: client.surname },
    { label: "Birth Date",     value: client.dateOfBirth },
    { label: "Gender",         value: client.gender },
    { label: "Retirement Age", value: client.retirementAge },
  ];

  return (
    <Section title="Summary">
      <div className={styles.summaryGrid}>
        {fields.map((f) => (
          <div key={f.label} className={styles.summaryCol}>
            <div className={styles.summaryColLabel}>{f.label}</div>
            <div className={styles.summaryColValue}>{f.value || <span className={styles.summaryEmpty}>—</span>}</div>
          </div>
        ))}
      </div>
    </Section>
  );
}

// ─── Main Page ────────────────────────────────────────────────────────────────
export default function AddNewInvestorPage() {
  const navigate = useNavigate();
  const location = useLocation();

  const [menuOpen, setMenuOpen] = useState(false);
  const [step, setStep] = useState(1);
  const [client, setClient] = useState<ClientDetails>(DEFAULT_CLIENT);
  const [application, setApplication] = useState<ApplicationDetails>(DEFAULT_APPLICATION);
  const [showUnsaved, setShowUnsaved] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const isDirty = client.product !== "" || client.givenNames !== "" || client.surname !== "";

  const handleCancelClick = () => {
    if (isDirty) setShowUnsaved(true);
    else navigate("/investors");
  };

  const handleDiscard = () => {
    setShowUnsaved(false);
    navigate("/investors");
  };

  const handleSubmit = async () => {
    setSubmitting(true);
    await new Promise((r) => setTimeout(r, 1000));
    setSubmitting(false);
    navigate("/investors");
  };

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden" }}>
      <Sidebar onOpenMenu={() => setMenuOpen(true)} />

      <div className={styles.page}>
        <div className={styles.header}>
          <div className={styles.breadcrumb}>
            <a onClick={() => navigate("/dashboard")}>Home</a>{" / "}
            <a onClick={() => navigate("/investors")}>Investors</a>{" / "}
            <span>Add New Investor</span>
          </div>
          <div className={styles.headerRow}>
            <h1 className={styles.pageTitle}>Add New Investor</h1>
            <button className={styles.btnCancel} onClick={handleCancelClick}>Cancel</button>
          </div>
        </div>

        <div className={styles.body}>
          <div className={styles.stepperCol}>
            <StepIndicator step={step} />
          </div>

          <div className={styles.formCol}>
            <div className={styles.formScroll}>
              {step === 1 && <Step1 data={client} onChange={(p) => setClient((c) => ({ ...c, ...p }))} />}
              {step === 2 && <Step2 data={application} onChange={(p) => setApplication((a) => ({ ...a, ...p }))} />}
              {step === 3 && <Step3 client={client} />}

              <div className={styles.formActions}>
                <div>
                  {step > 1 && (
                    <button className={styles.btnOutline} onClick={() => setStep((s) => s - 1)}>Back</button>
                  )}
                </div>
                <div style={{ display: "flex", gap: 10 }}>
                  <button className={styles.btnOutline} onClick={handleCancelClick}>Cancel</button>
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

      {showUnsaved && (
        <UnsavedDialog
          onStay={() => setShowUnsaved(false)}
          onDiscard={handleDiscard}
        />
      )}

      <MenuOverlay visible={menuOpen} onClose={() => setMenuOpen(false)} />
    </div>
  );
}
*/

import { useState, useCallback, forwardRef, useRef, useEffect } from "react";
import ReactDOM from "react-dom";
import { useNavigate } from "react-router-dom";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
import styles from "./AddNewInvestor.module.css";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

function strToDate(s: string): Date | null {
  if (!s) return null;
  const [y, m, d] = s.split("-").map(Number);
  return new Date(y, m - 1, d);
}
function dateToStr(d: Date | null): string {
  if (!d) return "";
  const yyyy = d.getFullYear();
  const mm = String(d.getMonth() + 1).padStart(2, "0");
  const dd = String(d.getDate()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd}`;
}

const CALENDAR_ICON = (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <rect x="3" y="4" width="18" height="18" rx="2" />
    <line x1="16" y1="2" x2="16" y2="6" />
    <line x1="8" y1="2" x2="8" y2="6" />
    <line x1="3" y1="10" x2="21" y2="10" />
  </svg>
);
const SEARCH_ICON = (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
    <circle cx="11" cy="11" r="8" /><line x1="21" y1="21" x2="16.65" y2="16.65" />
  </svg>
);

const DateInput = forwardRef<HTMLInputElement, React.InputHTMLAttributes<HTMLInputElement> & { hasError?: boolean }>(
  ({ hasError, ...props }, ref) => (
    <div className={styles.dateInputWrap}>
      <input ref={ref} {...props} className={`${styles.input} ${hasError ? styles.inputError : ""}`} />
      <span className={styles.calIcon}>{CALENDAR_ICON}</span>
    </div>
  )
);

interface ProductNode { productId: number; productName: string; productShortCode: string; displayLabel: string; }
interface ProductGroupNode { groupId: number; groupName: string; products: ProductNode[]; }
interface ProductTreeResponse { fundId: number; fundName: string; groups: ProductGroupNode[]; }
interface InvestmentOption { investmentId: number; investmentName: string; displayLabel: string; }

const CONTACT_METHOD_OPTIONS = [
  { value: "EMAIL",          label: "Email" },
  { value: "MOBILE",         label: "Mobile" },
  { value: "PRIMARY_PHONE",  label: "Primary Phone" },
  { value: "SECONDARY_PHONE",label: "Secondary Phone" },
];

interface ClientDetails {
  productId: number | null; productLabel: string; startDate: string;
  title: string; givenNames: string; surname: string; gender: string;
  dateOfBirth: string; retirementAge: string; taxFileNumber: string;
  email: string; primaryPhone: string; preferredContactMethod: string;
  mobile: string; secondaryPhone: string; nextBestContactMethod: string;
  country: string; streetNumber: string; townCity: string;
  propertyName: string; streetName1: string; streetName2: string;
  district: string; postCode: string;
}
interface InvestmentRow {
  id: string; investmentId: number | null; investmentLabel: string; strategyPct: string;
}
interface ApplicationDetails { addInvestments: boolean; investments: InvestmentRow[]; }

const DEFAULT_CLIENT: ClientDetails = {
  productId: null, productLabel: "", startDate: "",
  title: "", givenNames: "", surname: "", gender: "",
  dateOfBirth: "", retirementAge: "65", taxFileNumber: "",
  email: "", primaryPhone: "", preferredContactMethod: "EMAIL",
  mobile: "", secondaryPhone: "", nextBestContactMethod: "MOBILE",
  country: "Australia", streetNumber: "", townCity: "",
  propertyName: "", streetName1: "", streetName2: "", district: "", postCode: "",
};
const DEFAULT_APPLICATION: ApplicationDetails = {
  addInvestments: false,
  investments: [{ id: crypto.randomUUID(), investmentId: null, investmentLabel: "", strategyPct: "" }],
};

// ─── Portal Dropdown — render vào body, thoát mọi overflow:hidden ─────────────
function DropdownPortal({
  anchorRef, open, children,
}: {
  anchorRef: React.RefObject<HTMLDivElement | null>;
  open: boolean;
  children: React.ReactNode;
}) {
  const [rect, setRect] = useState<DOMRect | null>(null);

  useEffect(() => {
    if (!open || !anchorRef.current) return;
    // Re-measure mỗi khi mở để handle scroll/resize
    setRect(anchorRef.current.getBoundingClientRect());
  }, [open, anchorRef]);

  if (!open || !rect) return null;

  const style: React.CSSProperties = {
    position: "fixed",
    top: rect.bottom + 4,
    left: rect.left,
    width: rect.width,
    zIndex: 9999,
    background: "#ffffff",
    border: "1px solid #d1d5db",
    borderRadius: 6,
    boxShadow: "0 4px 16px rgba(0,0,0,0.12)",
    maxHeight: 240,
    overflowY: "auto",
  };

  return ReactDOM.createPortal(
    <div style={style}>{children}</div>,
    document.body
  );
}

// ─── Typeahead: Product ───────────────────────────────────────
function ProductTypeahead({ value, label, onChange, hasError }: {
  value: number | null; label: string;
  onChange: (id: number, label: string) => void;
  hasError?: boolean;
}) {
  const [query, setQuery] = useState(label);
  const [tree, setTree] = useState<ProductTreeResponse[]>([]);
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    setLoading(true);
    fetch(`${API_BASE}/api/v1/customer/products/tree`)
      .then((r) => r.json())
      .then((data: ProductTreeResponse[]) => setTree(data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => { setQuery(label); }, [label]);

  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (ref.current && !ref.current.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener("mousedown", handler);
    return () => document.removeEventListener("mousedown", handler);
  }, []);

  const q = query.toLowerCase();
  const filtered: ProductNode[] = tree.flatMap((fund) =>
    fund.groups.flatMap((group) =>
      group.products.filter(
        (p) => !q || p.displayLabel.toLowerCase().includes(q) || p.productName.toLowerCase().includes(q)
      )
    )
  );

  return (
    <div ref={ref} className={styles.typeaheadWrap}>
      <div className={styles.searchInputWrap}>
        <input
          className={`${styles.input} ${hasError ? styles.inputError : ""}`}
          placeholder="Fund Name / Product Group Name / Product Name"
          value={query}
          onChange={(e) => { setQuery(e.target.value); setOpen(true); }}
          onFocus={() => setOpen(true)}
          autoComplete="off"
        />
        <span className={styles.searchIcon}>{SEARCH_ICON}</span>
      </div>
      <DropdownPortal anchorRef={ref} open={open}>
        {loading && <div className={styles.dropdownItem}>Loading…</div>}
        {!loading && filtered.length === 0 && <div className={styles.dropdownItem}>No results</div>}
        {!loading && filtered.map((p) => (
          <div
            key={p.productId}
            className={`${styles.dropdownItem} ${value === p.productId ? styles.dropdownItemActive : ""}`}
            onMouseDown={() => {
              onChange(p.productId, p.displayLabel);
              setQuery(p.displayLabel);
              setOpen(false);
            }}
          >
            {p.displayLabel}
          </div>
        ))}
      </DropdownPortal>
    </div>
  );
}

// ─── Typeahead: Investment ────────────────────────────────────
function InvestmentTypeahead({ value, label, productId, onChange, hasError }: {
  value: number | null; label: string; productId: number | null;
  onChange: (id: number, label: string) => void;
  hasError?: boolean;
}) {
  const [query, setQuery] = useState(label);
  const [options, setOptions] = useState<InvestmentOption[]>([]);
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const ref = useRef<HTMLDivElement>(null);
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => { setQuery(label); }, [label]);

  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (ref.current && !ref.current.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener("mousedown", handler);
    return () => document.removeEventListener("mousedown", handler);
  }, []);

  const fetchOptions = useCallback((q: string) => {
    if (!productId) return;
    if (debounceRef.current) clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => {
      setLoading(true);
      fetch(`${API_BASE}/api/v1/customer/investments/search?productId=${productId}&query=${encodeURIComponent(q)}`)
        .then((r) => r.json())
        .then((data: InvestmentOption[]) => setOptions(data))
        .catch(console.error)
        .finally(() => setLoading(false));
    }, 250);
  }, [productId]);

  return (
    <div ref={ref} className={styles.typeaheadWrap}>
      <div className={styles.searchInputWrap}>
        <input
          className={`${styles.input} ${hasError ? styles.inputError : ""}`}
          placeholder={productId ? "Enter investment Id or name" : "Select a product first"}
          value={query}
          disabled={!productId}
          onChange={(e) => { setQuery(e.target.value); fetchOptions(e.target.value); setOpen(true); }}
          onFocus={() => { if (productId) { fetchOptions(query); setOpen(true); } }}
          autoComplete="off"
        />
        <span className={styles.searchIcon}>{SEARCH_ICON}</span>
      </div>
      <DropdownPortal anchorRef={ref} open={open && !!productId}>
        {loading && <div className={styles.dropdownItem}>Loading…</div>}
        {!loading && options.length === 0 && <div className={styles.dropdownItem}>No results</div>}
        {!loading && options.map((inv) => (
          <div
            key={inv.investmentId}
            className={`${styles.dropdownItem} ${value === inv.investmentId ? styles.dropdownItemActive : ""}`}
            onMouseDown={() => {
              onChange(inv.investmentId, inv.displayLabel);
              setQuery(inv.displayLabel);
              setOpen(false);
            }}
          >
            {inv.displayLabel}
          </div>
        ))}
      </DropdownPortal>
    </div>
  );
}

function sumPct(rows: InvestmentRow[]): number {
  return rows.reduce((acc, r) => { const n = parseFloat(r.strategyPct); return acc + (isNaN(n) ? 0 : n); }, 0);
}

function UnsavedDialog({ onStay, onDiscard }: { onStay: () => void; onDiscard: () => void }) {
  return (
    <div className={styles.dialogOverlay}>
      <div className={styles.dialogBox}>
        <h3 className={styles.dialogTitle}>Unsaved changes</h3>
        <p className={styles.dialogMsg}>Any unsaved changes will be lost.</p>
        <p className={styles.dialogMsg}>Are you sure you want to cancel?</p>
        <div className={styles.dialogActions}>
          <button className={styles.btnOutline} onClick={onStay}>Stay on Page</button>
          <button className={styles.btnPrimary} onClick={onDiscard}>Discard changes</button>
        </div>
      </div>
    </div>
  );
}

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
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="3" strokeLinecap="round">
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

function Section({ title, children, headerRight }: { title: string; children: React.ReactNode; headerRight?: React.ReactNode }) {
  return (
    <div className={styles.section}>
      <div className={styles.sectionHeader}>
        <span className={styles.sectionTitle}>{title}</span>
        {headerRight}
      </div>
      <div className={styles.sectionBody}>{children}</div>
    </div>
  );
}

function Field({ label, required, children }: { label: string; required?: boolean; children: React.ReactNode }) {
  return (
    <div className={styles.fieldGroup}>
      <label className={styles.fieldLabel}>{label}{required && <span className={styles.required}> *</span>}</label>
      {children}
    </div>
  );
}

function SelectField({ value, onChange, options, placeholder }: {
  value: string; onChange: (v: string) => void;
  options: { value: string; label: string }[];
  placeholder?: string;
}) {
  return (
    <div className={styles.selectWrap}>
      <select className={styles.select} value={value} onChange={(e) => onChange(e.target.value)}>
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
      </select>
      <svg className={styles.selectChevron} width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
        <polyline points="6 9 12 15 18 9" />
      </svg>
    </div>
  );
}

function Step1({ data, onChange }: { data: ClientDetails; onChange: (p: Partial<ClientDetails>) => void }) {
  const [showTfn, setShowTfn] = useState(false);
  const [touched, setTouched] = useState<Record<string, boolean>>({});
  const blur = (field: string) => setTouched((t) => ({ ...t, [field]: true }));
  const tfnValid = (v: string) => /^\d{8,9}$/.test(v);
  const err = (field: string, val: string) => {
    if (!touched[field]) return false;
    if (field === "taxFileNumber") return !tfnValid(val);
    return !val;
  };
  const TITLE_OPTIONS = ["Mr", "Mrs", "Ms", "Miss", "Dr", "Prof"].map((v) => ({ value: v.toUpperCase(), label: v }));
  const GENDER_OPTIONS = [{ value: "MALE", label: "Male" }, { value: "FEMALE", label: "Female" }];

  return (
    <>
      <Section title="Product Details">
        <div className={styles.grid2}>
          <Field label="Product" required>
            <ProductTypeahead
              value={data.productId} label={data.productLabel}
              onChange={(id, label) => onChange({ productId: id, productLabel: label })}
              hasError={touched["product"] && !data.productId}
            />
            {touched["product"] && !data.productId && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
          <Field label="Start Date" required>
            <DatePicker
              selected={strToDate(data.startDate)}
              onChange={(date: Date | null) => onChange({ startDate: dateToStr(date) })}
              dateFormat="dd/MM/yyyy" placeholderText="dd/MM/yyyy"
              showMonthDropdown showYearDropdown dropdownMode="select"
              minDate={new Date("1900-01-01")} maxDate={new Date()}
              popperPlacement="bottom-start"
              onBlur={() => blur("startDate")}
              customInput={<DateInput hasError={touched["startDate"] && !data.startDate} />}
            />
            {touched["startDate"] && !data.startDate && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
        </div>
      </Section>

      <Section title="Personal Details">
        <div className={styles.grid3}>
          <Field label="Title">
            <SelectField value={data.title} onChange={(v) => onChange({ title: v })} options={TITLE_OPTIONS} placeholder="Select" />
          </Field>
          <Field label="Given Names" required>
            <input className={`${styles.input} ${err("givenNames", data.givenNames) ? styles.inputError : ""}`}
              value={data.givenNames} onChange={(e) => onChange({ givenNames: e.target.value })} onBlur={() => blur("givenNames")} />
            {err("givenNames", data.givenNames) && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
          <Field label="Surname" required>
            <input className={`${styles.input} ${err("surname", data.surname) ? styles.inputError : ""}`}
              value={data.surname} onChange={(e) => onChange({ surname: e.target.value })} onBlur={() => blur("surname")} />
            {err("surname", data.surname) && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
          <Field label="Gender" required>
            <SelectField value={data.gender} onChange={(v) => onChange({ gender: v })} options={GENDER_OPTIONS} placeholder="Select" />
          </Field>
          <Field label="Date of Birth" required>
            <DatePicker
              selected={strToDate(data.dateOfBirth)}
              onChange={(date: Date | null) => onChange({ dateOfBirth: dateToStr(date) })}
              dateFormat="dd/MM/yyyy" placeholderText="dd/MM/yyyy"
              showMonthDropdown showYearDropdown dropdownMode="select"
              yearDropdownItemNumber={100} scrollableYearDropdown
              minDate={new Date("1900-01-01")} maxDate={new Date()}
              popperPlacement="bottom-start"
              onBlur={() => blur("dateOfBirth")}
              customInput={<DateInput hasError={touched["dateOfBirth"] && !data.dateOfBirth} />}
            />
            {touched["dateOfBirth"] && !data.dateOfBirth && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
          <Field label="Retirement Age">
            <input className={styles.input} value={data.retirementAge} onChange={(e) => onChange({ retirementAge: e.target.value })} />
          </Field>
          <Field label="Tax File Number" required>
            <div className={styles.tfnWrap}>
              <input
                className={`${styles.input} ${err("taxFileNumber", data.taxFileNumber) ? styles.inputError : ""}`}
                type={showTfn ? "text" : "password"} value={data.taxFileNumber}
                maxLength={9} placeholder="8-9 digit number"
                onChange={(e) => { const val = e.target.value.replace(/\D/g, ""); onChange({ taxFileNumber: val }); }}
                onBlur={() => blur("taxFileNumber")}
              />
              <button type="button" className={styles.tfnToggle} onClick={() => setShowTfn((v) => !v)}>
                {showTfn
                  ? <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94" /><path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19" /><line x1="1" y1="1" x2="23" y2="23" /></svg>
                  : <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" /><circle cx="12" cy="12" r="3" /></svg>
                }
              </button>
            </div>
            {touched["taxFileNumber"] && !tfnValid(data.taxFileNumber) && (
              <span className={styles.fieldError}>
                {!data.taxFileNumber ? "This field is required." : "TFN must be 8 or 9 numeric digits."}
              </span>
            )}
          </Field>
        </div>
      </Section>

      <Section title="Contact Details">
        <div className={styles.grid3}>
          <Field label="Email">
            <input className={styles.input} type="email" value={data.email} onChange={(e) => onChange({ email: e.target.value })} />
          </Field>
          <Field label="Primary/Home Phone">
            <input className={styles.input} type="tel" value={data.primaryPhone} onChange={(e) => onChange({ primaryPhone: e.target.value })} />
          </Field>
          <Field label="Preferred Contact Method">
            <SelectField value={data.preferredContactMethod} onChange={(v) => onChange({ preferredContactMethod: v })} options={CONTACT_METHOD_OPTIONS} />
          </Field>
          <Field label="Mobile">
            <input className={styles.input} type="tel" value={data.mobile} onChange={(e) => onChange({ mobile: e.target.value })} />
          </Field>
          <Field label="Secondary/Work Phone">
            <input className={styles.input} type="tel" value={data.secondaryPhone} onChange={(e) => onChange({ secondaryPhone: e.target.value })} />
          </Field>
          <Field label="Next Best Contact Method">
            <SelectField value={data.nextBestContactMethod} onChange={(v) => onChange({ nextBestContactMethod: v })} options={CONTACT_METHOD_OPTIONS} />
          </Field>
        </div>
      </Section>

      <Section title="Address">
        <div className={styles.grid3}>
          <Field label="Country">
            <input className={styles.input} value={data.country} onChange={(e) => onChange({ country: e.target.value })} />
          </Field>
          <Field label="Street Number" required>
            <input className={styles.input} value={data.streetNumber} onChange={(e) => onChange({ streetNumber: e.target.value })} />
          </Field>
          <Field label="Town / City" required>
            <input className={styles.input} value={data.townCity} onChange={(e) => onChange({ townCity: e.target.value })} />
          </Field>
          <Field label="Property Name">
            <input className={styles.input} value={data.propertyName} onChange={(e) => onChange({ propertyName: e.target.value })} />
          </Field>
          <Field label="Street Name 1" required>
            <input className={styles.input} value={data.streetName1} onChange={(e) => onChange({ streetName1: e.target.value })} />
          </Field>
          <Field label="Street Name 2">
            <input className={styles.input} value={data.streetName2} onChange={(e) => onChange({ streetName2: e.target.value })} />
          </Field>
          <Field label="District" required>
            <input className={styles.input} value={data.district} onChange={(e) => onChange({ district: e.target.value })} />
          </Field>
          <Field label="Post Code" required>
            <input className={styles.input} value={data.postCode} onChange={(e) => onChange({ postCode: e.target.value })} />
          </Field>
        </div>
      </Section>
    </>
  );
}

function Step2({ data, onChange, productId }: {
  data: ApplicationDetails; onChange: (p: Partial<ApplicationDetails>) => void; productId: number | null;
}) {
  const [submitAttempted] = useState(false);
  const total = sumPct(data.investments);
  const totalOk = Math.abs(total - 100) < 0.000001;

  const addRow = () => {
    onChange({ investments: [{ id: crypto.randomUUID(), investmentId: null, investmentLabel: "", strategyPct: "" }, ...data.investments] });
  };
  const removeRow = (id: string) => {
    if (data.investments.length <= 1) return;
    onChange({ investments: data.investments.filter((r) => r.id !== id) });
  };
  const updateRow = (id: string, patch: Partial<InvestmentRow>) => {
    onChange({ investments: data.investments.map((r) => r.id === id ? { ...r, ...patch } : r) });
  };

  return (
    <>
      <Section title="Investments">
        <label className={styles.checkboxLabel}>
          <input type="checkbox" className={styles.checkbox} checked={data.addInvestments}
            onChange={(e) => onChange({ addInvestments: e.target.checked })} />
          Add investments
        </label>
      </Section>

      {data.addInvestments && (
        <Section
          title="Investment Selection"
          headerRight={
            <button className={styles.btnAddNew} onClick={addRow}>
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
                <line x1="12" y1="5" x2="12" y2="19" /><line x1="5" y1="12" x2="19" y2="12" />
              </svg>
              Add New
            </button>
          }
        >
          <div className={styles.investHeader}>
            <span className={styles.investColLabel}>Investment <span className={styles.required}>*</span></span>
            <span className={styles.investColLabel}>Investment Strategy % <span className={styles.required}>*</span></span>
            <span style={{ width: 32 }} />
          </div>
          <div className={styles.investRows}>
            {data.investments.map((row) => {
              const invErr = submitAttempted && !row.investmentId;
              const pctErr = submitAttempted && !row.strategyPct;
              return (
                <div key={row.id} className={styles.investRow}>
                  <div>
                    <InvestmentTypeahead
                      value={row.investmentId} label={row.investmentLabel} productId={productId}
                      onChange={(id, label) => updateRow(row.id, { investmentId: id, investmentLabel: label })}
                      hasError={invErr}
                    />
                    {invErr && <span className={styles.fieldError}>This field is required.</span>}
                  </div>
                  <div>
                    <input
                      className={`${styles.input} ${(!totalOk && row.strategyPct) || pctErr ? styles.inputError : ""}`}
                      placeholder="0.000000%"
                      value={row.strategyPct}
                      onChange={(e) => { const raw = e.target.value.replace("%", ""); updateRow(row.id, { strategyPct: raw }); }}
                      onBlur={(e) => { const n = parseFloat(e.target.value); if (!isNaN(n)) updateRow(row.id, { strategyPct: n.toFixed(6) }); }}
                    />
                    {pctErr && <span className={styles.fieldError}>This field is required.</span>}
                  </div>
                  <button className={styles.btnDelete} onClick={() => removeRow(row.id)} disabled={data.investments.length === 1} title="Remove">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                      <polyline points="3 6 5 6 21 6" />
                      <path d="M19 6l-1 14H6L5 6" /><path d="M10 11v6M14 11v6" /><path d="M9 6V4h6v2" />
                    </svg>
                  </button>
                </div>
              );
            })}
          </div>
          <div className={styles.investTotal}>
            <span className={`${styles.totalValue} ${!totalOk && total > 0 ? styles.totalError : ""}`}>
              {total.toFixed(6)}%
            </span>
            {!totalOk && total > 0 && <span className={styles.totalErrorMsg}>The total of all investment strategies must equal 100%.</span>}
          </div>
        </Section>
      )}
    </>
  );
}

function Step3({ client }: { client: ClientDetails }) {
  const contactLabel = (val: string) => CONTACT_METHOD_OPTIONS.find((o) => o.value === val)?.label ?? val;
  const fields = [
    { label: "Product",           value: client.productLabel },
    { label: "Given Names",       value: client.givenNames },
    { label: "Surname",           value: client.surname },
    { label: "Birth Date",        value: client.dateOfBirth },
    { label: "Gender",            value: client.gender },
    { label: "Retirement Age",    value: client.retirementAge },
    { label: "Preferred Contact", value: contactLabel(client.preferredContactMethod) },
  ];
  return (
    <Section title="Summary">
      <div className={styles.summaryGrid}>
        {fields.map((f) => (
          <div key={f.label} className={styles.summaryCol}>
            <div className={styles.summaryColLabel}>{f.label}</div>
            <div className={styles.summaryColValue}>{f.value || <span className={styles.summaryEmpty}>—</span>}</div>
          </div>
        ))}
      </div>
    </Section>
  );
}

export default function AddNewInvestorPage() {
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);
  const [step, setStep] = useState(1);
  const [client, setClient] = useState<ClientDetails>(DEFAULT_CLIENT);
  const [application, setApplication] = useState<ApplicationDetails>(DEFAULT_APPLICATION);
  const [showUnsaved, setShowUnsaved] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  const isDirty = client.productId !== null || client.givenNames !== "" || client.surname !== "";
  const handleCancelClick = () => { if (isDirty) setShowUnsaved(true); else navigate("/investors"); };
  const handleDiscard = () => { setShowUnsaved(false); navigate("/investors"); };

  const buildPayload = () => ({
    productId: client.productId,
    startDate: client.startDate,
    title: client.title || null,
    givenName: client.givenNames,
    surname: client.surname,
    gender: client.gender,
    dateOfBirth: client.dateOfBirth,
    retirementAge: parseInt(client.retirementAge, 10),
    taxFileNumber: client.taxFileNumber,
    email: client.email,
    primaryPhone: client.primaryPhone,
    preferredContactMethod: client.preferredContactMethod,
    mobile: client.mobile,
    secondaryPhone: client.secondaryPhone,
    nextBestContactMethod: client.nextBestContactMethod,
    streetNumber: client.streetNumber,
    streetName1: client.streetName1,
    streetName2: client.streetName2 || null,
    propertyName: client.propertyName || null,
    townCity: client.townCity,
    district: client.district,
    postCode: client.postCode,
    investments: application.addInvestments && application.investments.some((r) => r.investmentId)
      ? application.investments.filter((r) => r.investmentId).map((r) => ({ investmentId: r.investmentId, strategyPct: parseFloat(r.strategyPct) }))
      : null,
  });

  const handleSubmit = async () => {
    setSubmitting(true);
    setSubmitError(null);
    try {
      const res = await fetch(`${API_BASE}/api/v1/customer/investor`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(buildPayload()),
      });
      if (!res.ok) { const err = await res.json(); throw new Error(err.message ?? "Submission failed"); }
      navigate("/investors");
    } catch (e: any) {
      setSubmitError(e.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden" }}>
      <Sidebar onOpenMenu={() => setMenuOpen(true)} />
      <div className={styles.page}>
        <div className={styles.header}>
          <div className={styles.breadcrumb}>
            <a onClick={() => navigate("/dashboard")}>Home</a>{" / "}
            <a onClick={() => navigate("/investors")}>Investors</a>{" / "}
            <span>Add New Investor</span>
          </div>
          <div className={styles.headerRow}>
            <h1 className={styles.pageTitle}>Add New Investor</h1>
            <button className={styles.btnCancel} onClick={handleCancelClick}>Cancel</button>
          </div>
        </div>
        <div className={styles.body}>
          <div className={styles.stepperCol}><StepIndicator step={step} /></div>
          <div className={styles.formCol}>
            <div className={styles.formScroll}>
              {step === 1 && <Step1 data={client} onChange={(p) => setClient((c) => ({ ...c, ...p }))} />}
              {step === 2 && <Step2 data={application} onChange={(p) => setApplication((a) => ({ ...a, ...p }))} productId={client.productId} />}
              {step === 3 && <Step3 client={client} />}
              {submitError && <div className={styles.submitError}>{submitError}</div>}
              <div className={styles.formActions}>
                <div>{step > 1 && <button className={styles.btnOutline} onClick={() => setStep((s) => s - 1)}>Back</button>}</div>
                <div style={{ display: "flex", gap: 10 }}>
                  <button className={styles.btnOutline} onClick={handleCancelClick}>Cancel</button>
                  {step < 3
                    ? <button className={styles.btnPrimary} onClick={() => setStep((s) => s + 1)}>Next</button>
                    : <button className={styles.btnPrimary} onClick={handleSubmit} disabled={submitting}>{submitting ? "Submitting…" : "Submit"}</button>
                  }
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      {showUnsaved && <UnsavedDialog onStay={() => setShowUnsaved(false)} onDiscard={handleDiscard} />}
      <MenuOverlay visible={menuOpen} onClose={() => setMenuOpen(false)} />
    </div>
  );
}