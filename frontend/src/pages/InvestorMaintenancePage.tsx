import { useState, useEffect, forwardRef } from "react";
import { useNavigate, useParams } from "react-router-dom";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
import styles from "./InvestorMaintenance.module.css";
import type { InvestorDetail, AccountRow, InvestorPatchPayload } from "../types/investorMaintenance";
import {
  getInvestorDetail,
  getInvestorAccounts,
  patchInvestor,
  exportInvestorAccountsCSV,
} from "../services/investorMaintenanceService";

/* ─── Constants ─────────────────────────────────────────────────── */
const CONTACT_METHOD_OPTIONS = [
  { value: "EMAIL",          label: "Email" },
  { value: "MOBILE",         label: "Mobile" },
  { value: "PRIMARY_PHONE",  label: "Primary Phone" },
  { value: "SECONDARY_PHONE",label: "Secondary Phone" },
];
const TITLE_OPTIONS = ["MR", "MRS", "MS", "MISS", "DR", "PROF"].map((v) => ({
  value: v,
  label: v.charAt(0) + v.slice(1).toLowerCase(),
}));
const GENDER_OPTIONS = [
  { value: "MALE",   label: "Male" },
  { value: "FEMALE", label: "Female" },
];
const ROWS_OPTIONS = [5, 10, 20];

/* ─── Helpers ───────────────────────────────────────────────────── */
function fmtBalance(n: number): string { return n.toFixed(2); }

function strToDate(s: string): Date | null {
  if (!s) return null;
  const [y, m, d] = s.split("-").map(Number);
  return new Date(y, m - 1, d);
}
function dateToStr(d: Date | null): string {
  if (!d) return "";
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}
function buildFullName(inv: InvestorDetail): string {
  const t = inv.title ? inv.title.charAt(0) + inv.title.slice(1).toLowerCase() + ". " : "";
  return `${t}${inv.givenName} ${inv.surname}`;
}
function contactLabel(val: string): string {
  return CONTACT_METHOD_OPTIONS.find((o) => o.value === val)?.label ?? val;
}

/* ─── DateInput ─────────────────────────────────────────────────── */
const CALENDAR_ICON = (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <rect x="3" y="4" width="18" height="18" rx="2" />
    <line x1="16" y1="2" x2="16" y2="6" /><line x1="8" y1="2" x2="8" y2="6" />
    <line x1="3" y1="10" x2="21" y2="10" />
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

/* ─── Shared components ─────────────────────────────────────────── */
function StatusBadge({ status }: { status: "ACTIVE" | "INACTIVE" }) {
  return (
    <span className={status === "ACTIVE" ? styles.badgeActive : styles.badgeInactive}>
      {status === "ACTIVE" ? "Active" : "Inactive"}
    </span>
  );
}

function CopyableId({ id }: { id: string }) {
  const [copied, setCopied] = useState(false);
  const [hovered, setHovered] = useState(false);

  const copy = () => {
    navigator.clipboard?.writeText(id).catch(() => {});
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div
      className={styles.investorIdRow}
      onMouseEnter={() => setHovered(true)}
      onMouseLeave={() => setHovered(false)}
    >
      Investor {id}
      {/* Copy button: ẩn mặc định, hiện khi hover */}
      <button
        className={styles.copyBtn}
        onClick={copy}
        title="Copy ID"
        style={{ opacity: hovered ? 1 : 0, transition: "opacity 0.15s" }}
      >
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
          <rect x="9" y="9" width="13" height="13" rx="2" />
          <path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1" />
        </svg>
      </button>
      {copied && <span className={styles.copiedBadge}>Id Copied!</span>}
    </div>
  );
}

function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className={styles.section}>
      <div className={styles.sectionHeader}><span className={styles.sectionTitle}>{title}</span></div>
      <div className={styles.sectionBody}>{children}</div>
    </div>
  );
}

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

function SelectField({ value, onChange, options, placeholder, disabled }: {
  value: string; onChange: (v: string) => void;
  options: { value: string; label: string }[];
  placeholder?: string; disabled?: boolean;
}) {
  return (
    <div className={styles.selectWrap}>
      <select className={styles.select} value={value} onChange={(e) => onChange(e.target.value)} disabled={disabled}>
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
      </select>
      <svg className={styles.selectChevron} width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
        <polyline points="6 9 12 15 18 9" />
      </svg>
    </div>
  );
}

/* ─── Loading / Error skeletons ─────────────────────────────────── */
function PageLoader() {
  return (
    <div style={{ display: "flex", alignItems: "center", justifyContent: "center", flex: 1, color: "#9aa0b0", fontSize: 14 }}>
      Loading…
    </div>
  );
}

function PageError({ message, onRetry }: { message: string; onRetry: () => void }) {
  return (
    <div style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", flex: 1, gap: 12 }}>
      <span style={{ color: "#dc2626", fontSize: 14 }}>{message}</span>
      <button onClick={onRetry} style={{ padding: "6px 16px", border: "1px solid #d1d5db", borderRadius: 6, cursor: "pointer", fontSize: 13 }}>
        Retry
      </button>
    </div>
  );
}

/* ─── Investor Header ───────────────────────────────────────────── */
function InvestorHeader({ investor, activeTab, onTabChange }: {
  investor: InvestorDetail;
  activeTab: "DASHBOARD" | "INVESTOR";
  onTabChange: (t: "DASHBOARD" | "INVESTOR") => void;
}) {
  const navigate = useNavigate();
  const name = buildFullName(investor);

  return (
    <div className={styles.header}>
      <div className={styles.breadcrumb}>
        <a onClick={() => navigate("/dashboard")}>Home</a>{" / "}
        <a onClick={() => navigate("/investors")}>Investor</a>{" / "}
        <span>{name} ({investor.investorId})</span>
      </div>
      <div className={styles.investorMeta}>
        <CopyableId id={investor.investorId} />
        <div className={styles.nameRow}>
          <h1 className={styles.investorName}>{name}</h1>
          <span className={styles.balanceLabel}>{fmtBalance(investor.totalBalance)} {investor.currency}</span>
          {investor.status === "INACTIVE" && <StatusBadge status="INACTIVE" />}
        </div>
      </div>
      <div className={styles.mainTabs}>
        {(["DASHBOARD", "INVESTOR"] as const).map((tab) => (
          <button key={tab} onClick={() => onTabChange(tab)}
            className={`${styles.mainTab} ${activeTab === tab ? styles.mainTabActive : ""}`}>
            {tab}
          </button>
        ))}
      </div>
    </div>
  );
}

/* ─── Dashboard Tab ─────────────────────────────────────────────── */
function DashboardTab({ 
  accounts, 
  loading, 
  error, 
  onRetry,
  investorId 
}: {
  accounts: AccountRow[];
  loading: boolean;
  error: string | null;
  onRetry: () => void;
  investorId: string;           // ← Thêm prop này
}) {
  const [filter, setFilter]       = useState<"ACTIVE" | "ALL">("ACTIVE");
  const [search, setSearch]       = useState("");
  const [page, setPage]           = useState(1);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [tooltip, setTooltip]     = useState<{ text: string; x: number; y: number } | null>(null);
  const [exporting, setExporting] = useState(false);

  const filtered = accounts.filter((a) => {
    const matchStatus = filter === "ALL" || a.status === filter;
    const matchSearch = !search
      || a.product.toLowerCase().includes(search.toLowerCase())
      || String(a.accountId).includes(search);
    return matchStatus && matchSearch;
  });

  const totalPages = Math.max(1, Math.ceil(filtered.length / rowsPerPage));
  const paginated  = filtered.slice((page - 1) * rowsPerPage, page * rowsPerPage);

  const handleExport = async () => {
    if (!investorId) return;
    setExporting(true);
    try {
      await exportInvestorAccountsCSV(investorId);
    } catch (e) {
      alert("Export failed. Please try again.");
      console.error(e);
    } finally {
      setExporting(false);
    }
  };

  if (loading) return <div className={styles.dashboardScroll}><PageLoader /></div>;
  if (error)   return <div className={styles.dashboardScroll}><PageError message={error} onRetry={onRetry} /></div>;

  return (
    <div className={styles.dashboardScroll}>
      <div className={styles.accountsCard}>

        {/* Row 1: title */}
        <div className={styles.cardTitleRow}>
          <span className={styles.cardTitle}>Accounts</span>
        </div>

        {/* Row 2: search | filter + export */}
        <div className={styles.cardToolbar}>
          <div className={styles.searchWrap}>
            <input className={styles.searchInput} placeholder="Enter name or Id"
              value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); }} />
            <span className={styles.searchIcon}>
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                <circle cx="11" cy="11" r="8" /><line x1="21" y1="21" x2="16.65" y2="16.65" />
              </svg>
            </span>
          </div>
          <div className={styles.cardToolbarRight}>
            <div className={styles.filterTabs}>
              {(["ACTIVE", "ALL"] as const).map((f) => (
                <button key={f} onClick={() => { setFilter(f); setPage(1); }}
                  className={`${styles.filterTab} ${filter === f ? styles.filterTabActive : ""}`}>{f}</button>
              ))}
            </div>
            <button 
              className={styles.exportBtn} 
              onClick={handleExport}
              disabled={exporting || accounts.length === 0}
            >
              {exporting ? "Exporting…" : "Export All to CSV"}
            </button>
          </div>
        </div>

        {/* Table */}
        <div className={styles.tableWrap}>
          <table className={styles.table}>
            <thead>
              <tr>
                {["#", "Product", "Product type", "Status", "Balance", "Uncollected charges", "Adviser", ""].map(
                  (h, i) => <th key={i}>{h}</th>
                )}
              </tr>
            </thead>
            <tbody>
              {paginated.length === 0 ? (
                <tr><td colSpan={8} className={styles.emptyCell}>No records found</td></tr>
              ) : paginated.map((acc) => (
                <tr key={acc.accountId} className={styles.tableRow}>
                  <td>{acc.accountId}</td>
                  <td>
                    <div className={styles.productCell}>
                      <svg className={styles.infoIcon} width="15" height="15" viewBox="0 0 24 24"
                        fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"
                        onMouseEnter={(e) => {
                          const r = e.currentTarget.getBoundingClientRect();
                          setTooltip({ text: acc.productFullLabel, x: r.left, y: r.bottom });
                        }}
                        onMouseLeave={() => setTooltip(null)}>
                        <circle cx="12" cy="12" r="10" />
                        <line x1="12" y1="8" x2="12" y2="12" />
                        <line x1="12" y1="16" x2="12.01" y2="16" />
                      </svg>
                      {acc.product}
                    </div>
                  </td>
                  <td>{acc.productType}</td>
                  <td><StatusBadge status={acc.status} /></td>
                  <td>{fmtBalance(acc.balance)} AUD</td>
                  <td>{fmtBalance(acc.uncollectedCharges)} AUD</td>
                  <td>{acc.adviser}</td>
                  <td>
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#9aa0b0" strokeWidth="2" strokeLinecap="round">
                      <line x1="5" y1="12" x2="19" y2="12" /><polyline points="12 5 19 12 12 19" />
                    </svg>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        <div className={styles.pagination}>
          <div className={styles.rowsPerPage}>
            <span className={styles.rowsPerPageLabel}>Rows per page:</span>
            <select className={styles.rowsSelect} value={rowsPerPage}
              onChange={(e) => { setRowsPerPage(Number(e.target.value)); setPage(1); }}>
              {ROWS_OPTIONS.map((r) => <option key={r} value={r}>{r}</option>)}
            </select>
          </div>
          <div className={styles.pagControls}>
            <button className={styles.pagBtn} onClick={() => setPage(1)} disabled={page === 1}>«</button>
            <button className={styles.pagBtn} onClick={() => setPage((p) => Math.max(1, p - 1))} disabled={page === 1}>‹</button>
            <span className={styles.pagInfo}>{page} of {totalPages}</span>
            <button className={styles.pagBtn} onClick={() => setPage((p) => Math.min(totalPages, p + 1))} disabled={page === totalPages}>›</button>
            <button className={styles.pagBtn} onClick={() => setPage(totalPages)} disabled={page === totalPages}>»</button>
          </div>
          <span className={styles.recordCount}>
            {filtered.length === 0 ? "0"
              : `${(page - 1) * rowsPerPage + 1}–${Math.min(page * rowsPerPage, filtered.length)}`}
            {" "}of {filtered.length} record(s)
          </span>
        </div>
      </div>

      {tooltip && (
        <div className={styles.tooltip} style={{ top: tooltip.y + 4, left: tooltip.x }}>
          {tooltip.text}
        </div>
      )}
    </div>
  );
}

/* ─── Investor Tab ──────────────────────────────────────────────── */
function InvestorTab({ investor, onInvestorUpdated }: {
  investor: InvestorDetail;
  onInvestorUpdated: (updated: InvestorDetail) => void;
}) {
  const [subTab,   setSubTab]   = useState<"DETAILS" | "PROCESSING">("DETAILS");
  //const [editing,  setEditing]  = useState(false);
  const [form,     setForm]     = useState<InvestorDetail>({ ...investor });
  const [saving,   setSaving]   = useState(false);
  const [saved,    setSaved]    = useState(false);
  const [saveError,setSaveError]= useState<string | null>(null);
  const [showTfn,  setShowTfn]  = useState(false);
  const [touched,  setTouched]  = useState<Record<string, boolean>>({});

  // Luôn ở edit mode
  const editing = true;

  // Sync form if parent investor changes (e.g. after save)
  useEffect(() => { setForm({ ...investor }); }, [investor]);

  const update = (patch: Partial<InvestorDetail>) => setForm((f) => ({ ...f, ...patch }));
  const blur   = (field: string) => setTouched((t) => ({ ...t, [field]: true }));

  const buildPayload = (): InvestorPatchPayload => ({
    title: form.title || null,
    givenName: form.givenName,
    surname: form.surname,
    gender: form.gender,
    dateOfBirth: form.dateOfBirth,
    retirementAge: Number(form.retirementAge),
    taxFileNumber: form.taxFileNumber,
    email: form.email,
    primaryPhone: form.primaryPhone,
    mobile: form.mobile,
    secondaryPhone: form.secondaryPhone || null,
    preferredContactMethod: form.preferredContactMethod,
    nextBestContactMethod: form.nextBestContactMethod,

    streetNumber: form.streetNumber,
    propertyName: form.propertyName || null,
    streetName1: form.streetName1,
    streetName2: form.streetName2 || null,

    city: form.city,

    district: form.district,
    postCode: form.postCode,
  });

  const handleSave = async () => {
    setSaving(true);
    setSaveError(null);
    try {
      const updated = await patchInvestor(investor.investorId, buildPayload());
      onInvestorUpdated(updated);
      setSaved(true);
      //setEditing(false);
      setTouched({});
      setTimeout(() => setSaved(false), 2500);
    } catch (e: unknown) {
      setSaveError(e instanceof Error ? e.message : "Save failed");
    } finally {
      setSaving(false);
    }
  };

  const handleCancel = () => {
    setForm({ ...investor });
    setSaveError(null);
    //setEditing(false);
    setTouched({});
  };

  const tfnValid = (v: string) => /^\d{8,9}$/.test(v);
  const err = (field: string, val: string) => {
    if (!editing || !touched[field]) return false;
    if (field === "taxFileNumber") return !tfnValid(val);
    return !val;
  };

  return (
    <div className={styles.investorTabWrap}>
      {/* Sticky sub-tab bar */}
      <div className={styles.subTabBar}>
        <div className={styles.subTabs}>
          {(["DETAILS", "PROCESSING"] as const).map((t) => (
            <button key={t} onClick={() => setSubTab(t)}
              className={`${styles.subTab} ${subTab === t ? styles.subTabActive : ""}`}>{t}</button>
          ))}
        </div>
        {subTab === "DETAILS" && (
          <div className={styles.subTabActions}>
            {/*
            {editing ? (
              <>
                <button className={styles.btnOutline} onClick={handleCancel}>Cancel</button>
                <button className={styles.btnPrimary} onClick={handleSave} disabled={saving}>
                  {saving ? "Saving…" : "Save"}
                </button>
              </>
            ) : (
              <>
                <button className={styles.btnOutline} onClick={() => setEditing(true)}>Edit</button>
                {saved && <span className={styles.savedMsg}>✓ Saved</span>}
              </>
            )}
            */}
            <div className={styles.subTabActions}>
            {/* Edit button — comment lại để dùng sau */}
            {/* {!editing && (
              <button className={styles.btnOutline} onClick={() => setEditing(true)}>Edit</button>
            )} */}

            {/* Luôn hiện Cancel + Save */}
            <>
              <button className={styles.btnOutline} onClick={handleCancel}>Cancel</button>
              <button className={styles.btnPrimary} onClick={handleSave} disabled={saving}>
                {saving ? "Saving…" : "Save"}
              </button>
            </>

            {saved && <span className={styles.savedMsg}>✓ Saved</span>}
          </div>
          </div>
        )}
      </div>

      <div className={styles.formScroll}>
        {subTab === "DETAILS" ? (
          <>
            {saveError && <div className={styles.errorBanner}>{saveError}</div>}

            {/* Personal Details */}
            <Section title="Personal Details">
              <div className={styles.grid3}>
                <Field label="Title">
                  <SelectField value={form.title ?? ""} onChange={(v) => update({ title: v })}
                    options={TITLE_OPTIONS} placeholder="Select" disabled={!editing} />
                </Field>
                <Field label="Given Names" required>
                  <input className={`${styles.input} ${err("givenName", form.givenName) ? styles.inputError : ""}`}
                    value={form.givenName} disabled={!editing}
                    onChange={(e) => update({ givenName: e.target.value })}
                    onBlur={() => blur("givenName")} />
                  {err("givenName", form.givenName) && <span className={styles.fieldError}>This field is required.</span>}
                </Field>
                <Field label="Surname" required>
                  <input className={`${styles.input} ${err("surname", form.surname) ? styles.inputError : ""}`}
                    value={form.surname} disabled={!editing}
                    onChange={(e) => update({ surname: e.target.value })}
                    onBlur={() => blur("surname")} />
                  {err("surname", form.surname) && <span className={styles.fieldError}>This field is required.</span>}
                </Field>
                <Field label="Gender" required>
                  <SelectField value={form.gender} onChange={(v) => update({ gender: v })}
                    options={GENDER_OPTIONS} placeholder="Select" disabled={!editing} />
                </Field>
                <Field label="Date of Birth" required>
                  <DatePicker
                    selected={strToDate(form.dateOfBirth)}
                    onChange={(date: Date | null) => update({ dateOfBirth: dateToStr(date) })}
                    dateFormat="dd/MM/yyyy" placeholderText="dd/MM/yyyy"
                    showMonthDropdown showYearDropdown dropdownMode="select"
                    yearDropdownItemNumber={100} scrollableYearDropdown
                    minDate={new Date("1900-01-01")} maxDate={new Date()}
                    popperPlacement="bottom-start" disabled={!editing}
                    onBlur={() => blur("dateOfBirth")}
                    customInput={<DateInput hasError={err("dateOfBirth", form.dateOfBirth)} />}
                  />
                  {err("dateOfBirth", form.dateOfBirth) && <span className={styles.fieldError}>This field is required.</span>}
                </Field>
                <Field label="Retirement Age">
                  <input className={styles.input} value={form.retirementAge} disabled={!editing}
                    onChange={(e) => update({ retirementAge: Number(e.target.value) })} />
                </Field>
                <Field label="Tax File Number" required>
                  <div className={styles.tfnWrap}>
                    <input
                      className={`${styles.input} ${err("taxFileNumber", form.taxFileNumber) ? styles.inputError : ""}`}
                      type={showTfn ? "text" : "password"} value={form.taxFileNumber}
                      maxLength={9} placeholder="8-9 digit number" disabled={!editing}
                      onChange={(e) => update({ taxFileNumber: e.target.value.replace(/\D/g, "") })}
                      onBlur={() => blur("taxFileNumber")}
                    />
                    <button type="button" className={styles.tfnToggle} onClick={() => setShowTfn(!showTfn)}>
                      {showTfn
                        ? <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94" /><path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19" /><line x1="1" y1="1" x2="23" y2="23" /></svg>
                        : <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" /><circle cx="12" cy="12" r="3" /></svg>
                      }
                    </button>
                  </div>
                  {editing && touched["taxFileNumber"] && !tfnValid(form.taxFileNumber) && (
                    <span className={styles.fieldError}>
                      {!form.taxFileNumber ? "This field is required." : "TFN must be 8 or 9 numeric digits."}
                    </span>
                  )}
                </Field>
              </div>
            </Section>

            {/* Contact Details */}
            <Section title="Contact Details">
              <div className={styles.grid3}>
                <Field label="Email">
                  <input className={styles.input} type="email" value={form.email} disabled={!editing}
                    onChange={(e) => update({ email: e.target.value })} />
                </Field>
                <Field label="Primary/Home Phone">
                  <input className={styles.input} type="tel" value={form.primaryPhone} disabled={!editing}
                    onChange={(e) => update({ primaryPhone: e.target.value })} />
                </Field>
                <Field label="Preferred Contact Method">
                  <SelectField value={form.preferredContactMethod}
                    onChange={(v) => update({ preferredContactMethod: v })}
                    options={CONTACT_METHOD_OPTIONS} disabled={!editing} />
                </Field>
                <Field label="Mobile">
                  <input className={styles.input} type="tel" value={form.mobile} disabled={!editing}
                    onChange={(e) => update({ mobile: e.target.value })} />
                </Field>
                <Field label="Secondary/Work Phone">
                  <input className={styles.input} type="tel" value={form.secondaryPhone} disabled={!editing}
                    onChange={(e) => update({ secondaryPhone: e.target.value })} />
                </Field>
                <Field label="Next Best Contact Method">
                  <SelectField value={form.nextBestContactMethod}
                    onChange={(v) => update({ nextBestContactMethod: v })}
                    options={CONTACT_METHOD_OPTIONS} disabled={!editing} />
                </Field>
              </div>
            </Section>

            {/* Address */}
            <Section title="Address">
              <div className={styles.grid3}>
                <Field label="Country" required>
                <input 
                  className={styles.input} 
                  value={"Australia"} 
                  disabled={!editing}
                />
              </Field>
                <Field label="Street Number" required>
                  <input className={styles.input} value={form.streetNumber} disabled={!editing}
                    onChange={(e) => update({ streetNumber: e.target.value })} />
                </Field>
                <Field label="Town / City" required>
                  <input className={styles.input} value={form.city} disabled={!editing}
                    onChange={(e) => update({ city: e.target.value })} />
                </Field>
                <Field label="Property Name">
                  <input className={styles.input} value={form.propertyName} disabled={!editing}
                    onChange={(e) => update({ propertyName: e.target.value })} />
                </Field>
                <Field label="Street Name 1" required>
                  <input className={styles.input} value={form.streetName1} disabled={!editing}
                    onChange={(e) => update({ streetName1: e.target.value })} />
                </Field>
                <Field label="Street Name 2">
                  <input className={styles.input} value={form.streetName2} disabled={!editing}
                    onChange={(e) => update({ streetName2: e.target.value })} />
                </Field>
                <Field label="District" required>
                  <input className={styles.input} value={form.district} disabled={!editing}
                    onChange={(e) => update({ district: e.target.value })} />
                </Field>
                <Field label="Post Code" required>
                  <input className={styles.input} value={form.postCode} disabled={!editing}
                    onChange={(e) => update({ postCode: e.target.value })} />
                </Field>
              </div>
            </Section>
          </>
        ) : (
          <div className={styles.processingEmpty}>Processing — coming soon</div>
        )}
      </div>
    </div>
  );
}

/* ─── Main Page ─────────────────────────────────────────────────── */
export default function InvestorMaintenancePage() {
  const { id: investorId } = useParams<{ id: string }>();
  const [menuOpen, setMenuOpen] = useState(false);
  const [mainTab, setMainTab]   = useState<"DASHBOARD" | "INVESTOR">("DASHBOARD");

  // Investor detail state
  const [investor,     setInvestor]     = useState<InvestorDetail | null>(null);
  const [invLoading,   setInvLoading]   = useState(true);
  const [invError,     setInvError]     = useState<string | null>(null);

  // Accounts state
  const [accounts,     setAccounts]     = useState<AccountRow[]>([]);
  const [accLoading,   setAccLoading]   = useState(true);
  const [accError,     setAccError]     = useState<string | null>(null);

  const id = investorId ?? "";

  const loadInvestor = async () => {
    if (!id) {
      console.error("No investorId from URL");
      return;
    }
    console.log("Fetching investor:", id);
    setInvLoading(true);
    setInvError(null);
    try {
      const data = await getInvestorDetail(id);
      console.log("Investor data:", data);
      setInvestor(data);
    } catch (e) {
      console.error("Load investor failed:", e);
      setInvError(e instanceof Error ? e.message : "Failed to load investor");
    } finally {
      setInvLoading(false);
    }
  };

  const loadAccounts = async () => {
    if (!id) return;
    setAccLoading(true);
    setAccError(null);
    try {
      const data = await getInvestorAccounts(id);
      setAccounts(data);
    } catch (e: unknown) {
      setAccError(e instanceof Error ? e.message : "Failed to load accounts");
    } finally {
      setAccLoading(false);
    }
  };

  useEffect(() => {
    loadInvestor();
    loadAccounts();
  }, [id]);

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden" }}>
      <Sidebar onOpenMenu={() => setMenuOpen(true)} />
      <div className={styles.page}>

        {/* Header — show skeleton while loading */}
        {invLoading ? (
          <div className={styles.header} style={{ minHeight: 120 }} />
        ) : invError ? (
          <div className={styles.header}>
            <div style={{ color: "#dc2626", fontSize: 13, padding: "16px 0" }}>{invError}</div>
          </div>
        ) : investor ? (
          <InvestorHeader investor={investor} activeTab={mainTab} onTabChange={setMainTab} />
        ) : null}

        <div className={styles.body}>
          {mainTab === "DASHBOARD" ? (
            <DashboardTab
              accounts={accounts}
              loading={accLoading}
              error={accError}
              onRetry={loadAccounts}
              investorId={id}
            />
          ) : (
            investor && (
              <InvestorTab
                investor={investor}
                onInvestorUpdated={(updated) => setInvestor(updated)}
              />
            )
          )}
        </div>
      </div>
      <MenuOverlay visible={menuOpen} onClose={() => setMenuOpen(false)} />
    </div>
  );
}