import { useState, useCallback } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
import styles from "./AddNewInvestor.module.css";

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
            <input
              type="date"
              className={`${styles.input} ${err("startDate", data.startDate) ? styles.inputError : ""}`}
              value={data.startDate}
              onChange={(e) => onChange({ startDate: e.target.value })}
              onBlur={() => blur("startDate")}
            />
            {err("startDate", data.startDate) && <span className={styles.fieldError}>This field is required.</span>}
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
            <SelectField value={data.gender} onChange={(v) => onChange({ gender: v })} options={["Male", "Female", "Non-binary", "Prefer not to say"]} placeholder="Select" />
          </Field>
          <Field label="Date of Birth" required>
            <input type="date" className={`${styles.input} ${err("dateOfBirth", data.dateOfBirth) ? styles.inputError : ""}`} value={data.dateOfBirth}
              onChange={(e) => onChange({ dateOfBirth: e.target.value })} onBlur={() => blur("dateOfBirth")} />
            {err("dateOfBirth", data.dateOfBirth) && <span className={styles.fieldError}>This field is required.</span>}
          </Field>
          <Field label="Retirement Age">
            <input className={styles.input} value={data.retirementAge} onChange={(e) => onChange({ retirementAge: e.target.value })} />
          </Field>

          <Field label="Tax File Number" required>
            <div className={styles.tfnWrap}>
              <input className={`${styles.input} ${err("taxFileNumber", data.taxFileNumber) ? styles.inputError : ""}`}
                type={showTfn ? "text" : "password"} value={data.taxFileNumber}
                onChange={(e) => onChange({ taxFileNumber: e.target.value })} onBlur={() => blur("taxFileNumber")} placeholder="•••••••••" />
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
            <SelectField value={data.preferredContactMethod} onChange={(v) => onChange({ preferredContactMethod: v })} options={["Mail", "Email", "Phone", "Mobile"]} />
          </Field>
          <Field label="Mobile">
            <input className={styles.input} type="tel" value={data.mobile} onChange={(e) => onChange({ mobile: e.target.value })} />
          </Field>
          <Field label="Secondary/Work Phone">
            <input className={styles.input} type="tel" value={data.secondaryPhone} onChange={(e) => onChange({ secondaryPhone: e.target.value })} />
          </Field>
          <Field label="Next Best Contact Method">
            <SelectField value={data.nextBestContactMethod} onChange={(v) => onChange({ nextBestContactMethod: v })} options={["Mobile", "Email", "Phone", "Mail"]} />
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
      {/* Investments toggle */}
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

      {/* Investment Selection — only visible when checked */}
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
          {/* Column headers */}
          <div className={styles.investHeader}>
            <span className={styles.investColLabel}>Investment <span className={styles.required}>*</span></span>
            <span className={styles.investColLabel}>Investment Strategy % <span className={styles.required}>*</span></span>
            <span style={{ width: 32 }} />
          </div>

          {/* Rows */}
          <div className={styles.investRows}>
            {data.investments.map((row, idx) => {
              const invErr = submitAttempted && !row.investment;
              const pctErr = submitAttempted && !row.strategyPct;
              return (
                <div key={row.id} className={styles.investRow}>
                  {/* Investment search */}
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

                  {/* Strategy % */}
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

                  {/* Delete — always show but disable on last row */}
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

          {/* Total */}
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
        {/* Header */}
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

        {/* Body */}
        <div className={styles.body}>
          {/* Stepper */}
          <div className={styles.stepperCol}>
            <StepIndicator step={step} />
          </div>

          {/* Form */}
          <div className={styles.formCol}>
            <div className={styles.formScroll}>
              {step === 1 && <Step1 data={client} onChange={(p) => setClient((c) => ({ ...c, ...p }))} />}
              {step === 2 && <Step2 data={application} onChange={(p) => setApplication((a) => ({ ...a, ...p }))} />}
              {step === 3 && <Step3 client={client} />}

              {/* Footer */}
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

      {/* Unsaved changes dialog */}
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