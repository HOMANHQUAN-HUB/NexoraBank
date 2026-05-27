import { useState, useEffect, useRef, forwardRef } from "react";
import { useNavigate, useParams } from "react-router-dom";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
import styles from "./InvestorAccountMaintenance.module.css";
import type {
  InvestorAccountHeader,
  InvestmentRow,
  InvestorAccountDetail,
} from "../types/investorAccountMaintenance";
import {
  getInvestorAccountHeader,
  getInvestorAccountInvestments,
  getInvestorAccountDetail,
  patchInvestorAccountDetail,
  patchInvestorAccountInvestments,
  exportInvestmentAccountsCSV,
  deleteInvestorAccountInvestment,
} from "../services/investorAccountMaintenanceService";

/* ─── Constants ─────────────────────────────────────────────────── */
const ROWS_OPTIONS = [5, 10, 20];
const MIN_DATE = new Date("1900-01-01");

/* ─── Helpers ───────────────────────────────────────────────────── */
function fmt2(n: number): string { return n.toFixed(2); }
function fmt6(n: number): string { return n.toFixed(6); }
function fmtPct2(n: number): string { return n.toFixed(2) + "%"; }
function fmtPct6(n: number): string { return n.toFixed(6) + "%"; }
function fmtDate(s: string): string {
  if (!s) return "-";
  const [y, m, d] = s.split("-");
  return `${d}/${m}/${y}`;
}
function strToDate(s: string): Date | null {
  if (!s) return null;
  const [y, m, d] = s.split("-").map(Number);
  return new Date(y, m - 1, d);
}
function dateToStr(d: Date | null): string {
  if (!d) return "";
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}
function buildInvestorFullName(h: InvestorAccountHeader): string {
  const t = h.investorTitle
    ? h.investorTitle.charAt(0) + h.investorTitle.slice(1).toLowerCase() + ". "
    : "";
  return `${t}${h.investorGivenName} ${h.investorSurname}`;
}

/* ─── SVG Icons ─────────────────────────────────────────────────── */
const CalendarIcon = () => (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <rect x="3" y="4" width="18" height="18" rx="2" />
    <line x1="16" y1="2" x2="16" y2="6" /><line x1="8" y1="2" x2="8" y2="6" />
    <line x1="3" y1="10" x2="21" y2="10" />
  </svg>
);

const SearchIcon = () => (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
    <circle cx="11" cy="11" r="8" /><line x1="21" y1="21" x2="16.65" y2="16.65" />
  </svg>
);

const TrashIcon = () => (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
    <polyline points="3 6 5 6 21 6" />
    <path d="M19 6l-1 14a2 2 0 01-2 2H8a2 2 0 01-2-2L5 6" />
    <path d="M10 11v6M14 11v6" />
    <path d="M9 6V4a1 1 0 011-1h4a1 1 0 011 1v2" />
  </svg>
);

/* ─── DateInput ─────────────────────────────────────────────────── */
const DateInput = forwardRef<HTMLInputElement, React.InputHTMLAttributes<HTMLInputElement> & { hasError?: boolean }>(
  ({ hasError, ...props }, ref) => (
    <div className={styles.dateInputWrap}>
      <input ref={ref} {...props} className={`${styles.input} ${hasError ? styles.inputError : ""}`} />
      <span className={styles.calIcon}><CalendarIcon /></span>
    </div>
  )
);
DateInput.displayName = "DateInput";

/* ─── Shared ────────────────────────────────────────────────────── */
function StatusBadge({ status }: { status: "ACTIVE" | "INACTIVE" }) {
  return (
    <span className={status === "ACTIVE" ? styles.badgeActive : styles.badgeInactive}>
      {status === "ACTIVE" ? "Active" : "Inactive"}
    </span>
  );
}

function CopyableId({ label, id }: { label: string; id: string }) {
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
      {label} {id}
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

/* ─── Page Header ───────────────────────────────────────────────── */
type MainTab = "DASHBOARD" | "ACCOUNT" | "INVESTMENTS" | "TRANSACTIONS";

function AccountHeader({
  header,
  activeTab,
  onTabChange,
}: {
  header: InvestorAccountHeader;
  activeTab: MainTab;
  onTabChange: (t: MainTab) => void;
}) {
  const navigate = useNavigate();
  const investorName = buildInvestorFullName(header);

  return (
    <div className={styles.header}>
      <div className={styles.breadcrumb}>
        <a onClick={() => navigate("/dashboard")}>Home</a>{" / "}
        <a onClick={() => navigate("/investors")}>Investor</a>{" / "}
        <a onClick={() => navigate(`/investors/${header.investorId}`)}>
          {investorName} ({header.investorId})
        </a>{" / "}
        <span>{header.productName} Account ({header.investorAccountId})</span>
      </div>
      <div className={styles.investorMeta}>
        <CopyableId label="Investor Account" id={header.investorAccountId} />
        <div className={styles.nameRow}>
          <h1 className={styles.productName}>{header.productName}</h1>
          <span className={styles.balanceLabel}>{fmt2(header.totalBalance)} {header.currency}</span>
          {header.status === "INACTIVE" && <StatusBadge status="INACTIVE" />}
        </div>
      </div>
      <div className={styles.mainTabs}>
        {(["DASHBOARD", "ACCOUNT", "INVESTMENTS", "TRANSACTIONS"] as MainTab[]).map((tab) => (
          <button
            key={tab}
            onClick={() => onTabChange(tab)}
            className={`${styles.mainTab} ${activeTab === tab ? styles.mainTabActive : ""}`}
          >
            {tab}
          </button>
        ))}
      </div>
    </div>
  );
}

/* ─── Pagination Component ──────────────────────────────────────── */
function Pagination({
  page, totalPages, rowsPerPage, totalRecords,
  onPage, onRowsPerPage,
}: {
  page: number; totalPages: number; rowsPerPage: number; totalRecords: number;
  onPage: (p: number) => void; onRowsPerPage: (r: number) => void;
}) {
  const start = totalRecords === 0 ? 0 : (page - 1) * rowsPerPage + 1;
  const end = Math.min(page * rowsPerPage, totalRecords);
  return (
    <div className={styles.pagination}>
      <div className={styles.rowsPerPage}>
        <span className={styles.rowsPerPageLabel}>Rows per page:</span>
        <select className={styles.rowsSelect} value={rowsPerPage} onChange={(e) => onRowsPerPage(Number(e.target.value))}>
          {ROWS_OPTIONS.map((r) => <option key={r} value={r}>{r}</option>)}
        </select>
      </div>
      <div className={styles.pagControls}>
        <button className={styles.pagBtn} onClick={() => onPage(1)} disabled={page === 1}>«</button>
        <button className={styles.pagBtn} onClick={() => onPage(page - 1)} disabled={page === 1}>‹</button>
        <span className={styles.pagInfo}>{page} of {totalPages}</span>
        <button className={styles.pagBtn} onClick={() => onPage(page + 1)} disabled={page === totalPages}>›</button>
        <button className={styles.pagBtn} onClick={() => onPage(totalPages)} disabled={page === totalPages}>»</button>
      </div>
      <span className={styles.recordCount}>
        {totalRecords === 0 ? "0" : `${start}–${end}`} of {totalRecords} record(s)
      </span>
    </div>
  );
}

/* ─── DASHBOARD TAB ─────────────────────────────────────────────── */
function DashboardTab({
  investments, loading, error, onRetry, investorAccountId,
}: {
  investments: InvestmentRow[];
  loading: boolean;
  error: string | null;
  onRetry: () => void;
  investorAccountId: string;
}) {
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(1);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [exporting, setExporting] = useState(false);

  const filtered = investments.filter(
    (inv) =>
      !search ||
      inv.name.toLowerCase().includes(search.toLowerCase()) ||
      String(inv.id).includes(search)
  );

  const sorted = [...filtered].sort((a, b) => b.id - a.id);
  const totalPages = Math.max(1, Math.ceil(sorted.length / rowsPerPage));
  const paginated = sorted.slice((page - 1) * rowsPerPage, page * rowsPerPage);

  const totalBalance = investments.reduce((s, i) => s + i.balance, 0);
  const totalUnits = investments.reduce((s, i) => s + i.units, 0);

  const handleExport = async () => {
    setExporting(true);
    try {
      await exportInvestmentAccountsCSV(investorAccountId, investments, totalBalance);
    } catch (e) {
      alert("Export failed. Please try again.");
      console.error(e);
    } finally {
      setExporting(false);
    }
  };

  if (loading) return <div className={styles.tabScroll}><PageLoader /></div>;
  if (error) return <div className={styles.tabScroll}><PageError message={error} onRetry={onRetry} /></div>;

  return (
    <div className={styles.tabScroll}>
      <div className={styles.card}>
        <div className={styles.cardTitleRow}>
          <span className={styles.cardTitle}>Investments</span>
        </div>

        <div className={styles.cardToolbar}>
          <div className={styles.searchWrap}>
            <input
              className={styles.searchInput}
              placeholder="Enter name or Id"
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(1); }}
            />
            <span className={styles.searchIcon}><SearchIcon /></span>
          </div>
          <button
            className={styles.exportBtn}
            onClick={handleExport}
            disabled={exporting || investments.length === 0}
          >
            {exporting ? "Exporting…" : "Export All to CSV"}
          </button>
        </div>

        <div className={styles.tableWrap}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>#</th>
                <th>Investment</th>
                <th>Strategy</th>
                <th>Balance</th>
                <th>Current Percentage</th>
                <th>Units</th>
                <th>Price</th>
                <th>Price date</th>
              </tr>
            </thead>
            <tbody>
              {paginated.length === 0 ? (
                <tr><td colSpan={8} className={styles.emptyCell}>No records found</td></tr>
              ) : (
                <>
                  {paginated.map((inv) => {
                    const currentPct = totalBalance > 0 ? (inv.balance / totalBalance) * 100 : 0;
                    return (
                      <tr key={inv.id} className={styles.tableRow}>
                        <td>{inv.id}</td>
                        <td>{inv.name}</td>
                        <td>{fmtPct6(inv.strategy)}</td>
                        <td>{fmt2(inv.balance)} AUD</td>
                        <td>{fmtPct2(currentPct)}</td>
                        <td>{fmt6(inv.units)}</td>
                        <td>{fmt6(inv.price)}</td>
                        <td>{fmtDate(inv.priceDate)}</td>
                      </tr>
                    );
                  })}
                  <tr className={styles.totalsRow}>
                    <td colSpan={3}><strong>Totals</strong></td>
                    <td><strong>{fmt2(totalBalance)} AUD</strong></td>
                    <td></td>
                    <td><strong>{fmt6(totalUnits)}</strong></td>
                    <td colSpan={2}></td>
                  </tr>
                </>
              )}
            </tbody>
          </table>
        </div>

        <Pagination
          page={page} totalPages={totalPages}
          rowsPerPage={rowsPerPage} totalRecords={filtered.length}
          onPage={setPage} onRowsPerPage={(r) => { setRowsPerPage(r); setPage(1); }}
        />
      </div>
    </div>
  );
}

/* ─── ACCOUNT TAB ───────────────────────────────────────────────── */
function AccountTab({ investorAccountId }: { investorAccountId: string }) {
  const [subTab, setSubTab] = useState<"DETAILS" | "PROCESSING">("DETAILS");
  const [detail, setDetail] = useState<InvestorAccountDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const editing = true;
  const [startDate, setStartDate] = useState("");
  const [originalDate, setOriginalDate] = useState("");
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [saveError, setSaveError] = useState<string | null>(null);
  const [dateError, setDateError] = useState<string | null>(null);
  const [touched, setTouched] = useState(false);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await getInvestorAccountDetail(investorAccountId);
      setDetail(data);
      setStartDate(data.startDate);
      setOriginalDate(data.startDate);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed to load account details");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [investorAccountId]);

  const hasChanges = startDate !== originalDate;

  const validateDate = (d: string): string | null => {
    if (!d) return "This field is required.";
    const date = strToDate(d);
    if (!date) return "Invalid date.";
    if (date < MIN_DATE) return "The date must be between 01/01/1900 and the current date.";
    if (date > new Date()) return "The date must be between 01/01/1900 and the current date.";
    return null;
  };

  const handleSave = async () => {
    setTouched(true);
    const err = validateDate(startDate);
    if (err) { setDateError(err); return; }
    setSaving(true);
    setSaveError(null);
    try {
      const updated = await patchInvestorAccountDetail(investorAccountId, { startDate });
      setDetail(updated);
      setStartDate(updated.startDate);
      setOriginalDate(updated.startDate);
      setSaved(true);
      setTouched(false);
      setDateError(null);
      setTimeout(() => setSaved(false), 2500);
    } catch (e) {
      setSaveError(e instanceof Error ? e.message : "Save failed");
    } finally {
      setSaving(false);
    }
  };

  const handleCancel = () => {
    setStartDate(originalDate);
    setTouched(false);
    setDateError(null);
    setSaveError(null);
  };

  if (loading) return <div style={{ display: "flex", flex: 1 }}><PageLoader /></div>;
  if (error) return <div style={{ display: "flex", flex: 1 }}><PageError message={error} onRetry={load} /></div>;

  return (
    <div className={styles.tabWrap}>
      <div className={styles.subTabBar}>
        <div className={styles.subTabs}>
          {(["DETAILS", "PROCESSING"] as const).map((t) => (
            <button key={t} onClick={() => setSubTab(t)}
              className={`${styles.subTab} ${subTab === t ? styles.subTabActive : ""}`}>{t}</button>
          ))}
        </div>
        {subTab === "DETAILS" && (
          <div className={styles.subTabActions}>
            <>
              <button className={styles.btnOutline} onClick={handleCancel} disabled={saving}>Cancel</button>
              <button className={styles.btnPrimary} onClick={handleSave} disabled={saving || !hasChanges}>
                {saving ? "Saving…" : "Save"}
              </button>
            </>
            {saved && <span className={styles.savedMsg}>✓ Saved</span>}
          </div>
        )}
      </div>

      <div className={styles.formScroll}>
        {subTab === "DETAILS" && detail ? (
          <>
            {saveError && <div className={styles.errorBanner}>{saveError}</div>}

            <Section title="Product">
              <div className={styles.fieldGroup}>
                <label className={styles.fieldLabel}>Product</label>
                <div className={styles.productLinks}>
                  <a className={styles.productLink} href="#">{detail.fundName}</a>
                  <span className={styles.productSep}>/</span>
                  <a className={styles.productLink} href="#">{detail.productGroupName}</a>
                  <span className={styles.productSep}>/</span>
                  <a className={styles.productLink} href="#">{detail.productName}</a>
                </div>
              </div>
            </Section>

            <Section title="Account Details">
              <div className={styles.grid2}>
                <div className={styles.fieldGroup}>
                  <label className={styles.fieldLabel}>Account Creation Date</label>
                  <span className={styles.readOnlyValue}>{fmtDate(detail.creationDate)}</span>
                </div>

                <div className={styles.fieldGroup}>
                  <label className={styles.fieldLabel}>
                    Start Date <span className={styles.required}>*</span>
                  </label>
                  {editing ? (
                    <>
                      <DatePicker
                        selected={strToDate(startDate)}
                        onChange={(date: Date | null) => {
                          const s = dateToStr(date);
                          setStartDate(s);
                          if (touched) setDateError(validateDate(s));
                        }}
                        dateFormat="dd/MM/yyyy"
                        placeholderText="dd/MM/yyyy"
                        showMonthDropdown showYearDropdown dropdownMode="select"
                        yearDropdownItemNumber={100} scrollableYearDropdown
                        minDate={MIN_DATE} maxDate={new Date()}
                        popperPlacement="bottom-start"
                        onBlur={() => {
                          setTouched(true);
                          setDateError(validateDate(startDate));
                        }}
                        customInput={<DateInput hasError={!!dateError} />}
                      />
                      {dateError && <span className={styles.fieldError}>{dateError}</span>}
                    </>
                  ) : (
                    <span className={styles.readOnlyValue}>{fmtDate(startDate)}</span>
                  )}
                </div>
              </div>
            </Section>
          </>
        ) : subTab === "PROCESSING" ? (
          <div className={styles.processingEmpty}>Processing — coming soon</div>
        ) : null}
      </div>
    </div>
  );
}

/* ─── INVESTMENTS TAB ───────────────────────────────────────────── */
type InvestmentFilter = "ALL" | "BALANCE" | "STRATEGY";

function InvestmentsTab({ investorAccountId }: { investorAccountId: string }) {
  const [subTab, setSubTab] = useState<"DETAILS" | "RECURRING_SWITCH">("DETAILS");
  const [investments, setInvestments] = useState<InvestmentRow[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const editing = true;
  const [editRows, setEditRows] = useState<InvestmentRow[]>([]);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [saveError, setSaveError] = useState<string | null>(null);
  const [strategyError, setStrategyError] = useState<string | null>(null);

  // Delete state
  const [deletingId, setDeletingId] = useState<number | null>(null);

  // Table state
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState<InvestmentFilter>("ALL");
  const [page, setPage] = useState(1);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [exporting, setExporting] = useState(false);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await getInvestorAccountInvestments(investorAccountId);
      setInvestments(data);
      setEditRows(data.map((r) => ({ ...r })));
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed to load investments");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [investorAccountId]);

  const currentRows = editing ? editRows : investments;

  const filtered = currentRows.filter(
    (inv) =>
      !search ||
      inv.name.toLowerCase().includes(search.toLowerCase()) ||
      String(inv.id).includes(search)
  );

  const sorted = [...filtered].sort((a, b) => b.id - a.id);
  const totalPages = Math.max(1, Math.ceil(sorted.length / rowsPerPage));
  const paginated = sorted.slice((page - 1) * rowsPerPage, page * rowsPerPage);

  const totalBalance = currentRows.reduce((s, i) => s + i.balance, 0);
  const totalUnits = currentRows.reduce((s, i) => s + i.units, 0);
  const totalStrategy = currentRows.reduce((s, i) => s + i.strategy, 0);

  const updateStrategy = (id: number, val: string) => {
    setEditRows((rows) =>
      rows.map((r) => r.id === id ? { ...r, strategy: parseFloat(val) || 0 } : r)
    );
    setStrategyError(null);
  };

  const handleSave = async () => {
    const total = editRows.reduce((s, r) => s + r.strategy, 0);
    if (Math.abs(total - 100) > 0.0001) {
      setStrategyError("The total of all investment strategies must equal 100%.");
      return;
    }
    setSaving(true);
    setSaveError(null);
    setStrategyError(null);
    try {
      const updated = await patchInvestorAccountInvestments(investorAccountId, {
        investments: editRows.map((r) => ({ id: r.id, strategy: r.strategy })),
      });
      setInvestments(updated);
      setEditRows(updated.map((r) => ({ ...r })));
      setSaved(true);
      setTimeout(() => setSaved(false), 2500);
    } catch (e) {
      setSaveError(e instanceof Error ? e.message : "Save failed");
    } finally {
      setSaving(false);
    }
  };

  const handleCancel = () => {
    setEditRows(investments.map((r) => ({ ...r })));
    setSaveError(null);
    setStrategyError(null);
  };

  /* ── Delete handler ─────────────────────────────────────────────── */
  const handleDelete = async (investmentId: number) => {
    setDeletingId(investmentId);
    setSaveError(null);
    try {
      const updated = await deleteInvestorAccountInvestment(investorAccountId, investmentId);
      setInvestments(updated);
      setEditRows(updated.map((r) => ({ ...r })));
      // If current page becomes empty after delete, go back one page
      const newTotalPages = Math.max(1, Math.ceil(updated.length / rowsPerPage));
      if (page > newTotalPages) setPage(newTotalPages);
    } catch (e) {
      setSaveError(e instanceof Error ? e.message : "Delete failed");
    } finally {
      setDeletingId(null);
    }
  };

  const handleExport = async () => {
    setExporting(true);
    try {
      await exportInvestmentAccountsCSV(investorAccountId, investments, totalBalance);
    } catch (e) {
      alert("Export failed."); console.error(e);
    } finally {
      setExporting(false);
    }
  };

  if (loading) return <div style={{ display: "flex", flex: 1 }}><PageLoader /></div>;
  if (error) return <div style={{ display: "flex", flex: 1 }}><PageError message={error} onRetry={load} /></div>;

  return (
    <div className={styles.tabWrap}>
      <div className={styles.subTabBar}>
        <div className={styles.subTabs}>
          {(["DETAILS", "RECURRING_SWITCH"] as const).map((t) => (
            <button key={t} onClick={() => setSubTab(t)}
              className={`${styles.subTab} ${subTab === t ? styles.subTabActive : ""}`}>
              {t === "RECURRING_SWITCH" ? "RECURRING SWITCH" : t}
            </button>
          ))}
        </div>
        {subTab === "DETAILS" && (
          <div className={styles.subTabActions}>
            <>
              <button className={styles.btnOutline} onClick={handleCancel} disabled={saving || deletingId !== null}>Cancel</button>
              <button className={styles.btnPrimary} onClick={handleSave} disabled={saving || deletingId !== null}>
                {saving ? "Saving…" : "Save"}
              </button>
            </>
            {saved && <span className={styles.savedMsg}>✓ Saved</span>}
          </div>
        )}
      </div>

      <div className={styles.formScroll}>
        {subTab === "DETAILS" ? (
          <>
            {saveError && <div className={styles.errorBanner}>{saveError}</div>}
            {strategyError && <div className={styles.errorBanner}>{strategyError}</div>}

            <div className={styles.card}>
              <div className={styles.cardTitleRow}>
                <span className={styles.cardTitle}>Investments</span>
              </div>

              <div className={styles.cardToolbar}>
                <div className={styles.searchWrap}>
                  <input
                    className={styles.searchInput}
                    placeholder="Enter name or Id"
                    value={search}
                    onChange={(e) => { setSearch(e.target.value); setPage(1); }}
                  />
                  <span className={styles.searchIcon}><SearchIcon /></span>
                </div>
                <div className={styles.cardToolbarRight}>
                  <div className={styles.filterTabs}>
                    {(["ALL", "BALANCE", "STRATEGY"] as InvestmentFilter[]).map((f) => (
                      <button key={f} onClick={() => { setFilter(f); setPage(1); }}
                        className={`${styles.filterTab} ${filter === f ? styles.filterTabActive : ""}`}>{f}</button>
                    ))}
                  </div>
                  <button className={styles.exportBtn} onClick={handleExport} disabled={exporting || investments.length === 0}>
                    {exporting ? "Exporting…" : "Export All to CSV"}
                  </button>
                </div>
              </div>

              <div className={styles.tableWrap}>
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Investment</th>
                      <th>Strategy</th>
                      <th>Balance</th>
                      <th>Current Percentage</th>
                      <th>Units</th>
                      <th>Price</th>
                      <th>Price date</th>
                      {editing && <th></th>}
                    </tr>
                  </thead>
                  <tbody>
                    {paginated.length === 0 ? (
                      <tr><td colSpan={editing ? 9 : 8} className={styles.emptyCell}>No records found</td></tr>
                    ) : (
                      <>
                        {paginated.map((inv) => {
                          const currentPct = totalBalance > 0 ? (inv.balance / totalBalance) * 100 : 0;
                          const editRow = editRows.find((r) => r.id === inv.id);
                          const isDeleting = deletingId === inv.id;
                          return (
                            <tr key={inv.id} className={`${styles.tableRow} ${isDeleting ? styles.tableRowDeleting : ""}`}>
                              <td>{inv.id}</td>
                              <td>{inv.name}</td>
                              <td>
                                {editing ? (
                                  <input
                                    className={styles.strategyInput}
                                    type="number"
                                    min={0} max={100}
                                    step={0.000001}
                                    value={editRow?.strategy ?? inv.strategy}
                                    onChange={(e) => updateStrategy(inv.id, e.target.value)}
                                    placeholder="0.000000%"
                                    disabled={isDeleting}
                                  />
                                ) : (
                                  fmtPct6(inv.strategy)
                                )}
                              </td>
                              <td>{fmt2(inv.balance)} AUD</td>
                              <td>{fmtPct2(currentPct)}</td>
                              <td>{fmt6(inv.units)}</td>
                              <td>{fmt6(inv.price)}</td>
                              <td>{fmtDate(inv.priceDate)}</td>
                              {editing && (
                                <td>
                                  <button
                                    className={styles.deleteBtn}
                                    title="Delete investment"
                                    onClick={() => handleDelete(inv.id)}
                                    disabled={isDeleting || saving}
                                  >
                                    {isDeleting ? (
                                      <span className={styles.deletingSpinner} />
                                    ) : (
                                      <TrashIcon />
                                    )}
                                  </button>
                                </td>
                              )}
                            </tr>
                          );
                        })}
                        <tr className={styles.totalsRow}>
                          <td colSpan={2}><strong>Totals</strong></td>
                          <td>
                            <strong>
                              {editing
                                ? fmtPct6(editRows.reduce((s, r) => s + r.strategy, 0))
                                : fmtPct6(totalStrategy)}
                            </strong>
                          </td>
                          <td><strong>{fmt2(totalBalance)} AUD</strong></td>
                          <td></td>
                          <td><strong>{fmt6(totalUnits)}</strong></td>
                          <td colSpan={editing ? 3 : 2}></td>
                        </tr>
                      </>
                    )}
                  </tbody>
                </table>
              </div>

              <Pagination
                page={page} totalPages={totalPages}
                rowsPerPage={rowsPerPage} totalRecords={filtered.length}
                onPage={setPage} onRowsPerPage={(r) => { setRowsPerPage(r); setPage(1); }}
              />
            </div>
          </>
        ) : (
          <div className={styles.processingEmpty}>Recurring Switch — coming soon</div>
        )}
      </div>
    </div>
  );
}

/* ─── TRANSACTIONS TAB ──────────────────────────────────────────── */
function TransactionsTab() {
  return (
    <div className={styles.tabScroll}>
      <div className={styles.processingEmpty}>Transactions — coming soon</div>
    </div>
  );
}

/* ─── MAIN PAGE ─────────────────────────────────────────────────── */
export default function InvestorAccountMaintenancePage() {
  const { id: investorAccountId } = useParams<{ id: string }>();
  const [menuOpen, setMenuOpen] = useState(false);
  const [mainTab, setMainTab] = useState<MainTab>("DASHBOARD");

  const [header, setHeader] = useState<InvestorAccountHeader | null>(null);
  const [headerLoading, setHeaderLoading] = useState(true);
  const [headerError, setHeaderError] = useState<string | null>(null);

  const [dashInvestments, setDashInvestments] = useState<InvestmentRow[]>([]);
  const [dashLoading, setDashLoading] = useState(true);
  const [dashError, setDashError] = useState<string | null>(null);

  const id = investorAccountId ?? "";

  const loadHeader = async () => {
    if (!id) return;
    setHeaderLoading(true);
    setHeaderError(null);
    try {
      const data = await getInvestorAccountHeader(id);
      setHeader(data);
    } catch (e) {
      setHeaderError(e instanceof Error ? e.message : "Failed to load");
    } finally {
      setHeaderLoading(false);
    }
  };

  const loadDashboard = async () => {
    if (!id) return;
    setDashLoading(true);
    setDashError(null);
    try {
      const data = await getInvestorAccountInvestments(id);
      setDashInvestments(data);
    } catch (e) {
      setDashError(e instanceof Error ? e.message : "Failed to load investments");
    } finally {
      setDashLoading(false);
    }
  };

  useEffect(() => {
    loadHeader();
    loadDashboard();
  }, [id]);

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden" }}>
      <Sidebar onOpenMenu={() => setMenuOpen(true)} />
      <div className={styles.page}>

        {headerLoading ? (
          <div className={styles.header} style={{ minHeight: 130 }} />
        ) : headerError ? (
          <div className={styles.header}>
            <div style={{ color: "#dc2626", fontSize: 13, padding: "16px 0" }}>{headerError}</div>
          </div>
        ) : header ? (
          <AccountHeader header={header} activeTab={mainTab} onTabChange={setMainTab} />
        ) : null}

        <div className={styles.body}>
          {mainTab === "DASHBOARD" && (
            <DashboardTab
              investments={dashInvestments}
              loading={dashLoading}
              error={dashError}
              onRetry={loadDashboard}
              investorAccountId={id}
            />
          )}
          {mainTab === "ACCOUNT" && <AccountTab investorAccountId={id} />}
          {mainTab === "INVESTMENTS" && <InvestmentsTab investorAccountId={id} />}
          {mainTab === "TRANSACTIONS" && <TransactionsTab />}
        </div>
      </div>
      <MenuOverlay visible={menuOpen} onClose={() => setMenuOpen(false)} />
    </div>
  );
}