import { useRef, useState } from "react";
import type { Investor, InvestorSearchParams } from "../../types/investor";
import { exportInvestorsCSV } from "../../services/investorService";
import styles from "./Investors.module.css";

type Props = {
  investors: Investor[];
  totalElements: number;
  totalPages: number;
  page: number;
  pageSize: number;
  state: "idle" | "loading" | "done" | "empty";
  searchParams: InvestorSearchParams;
  onPageChange: (page: number) => void;
  onPageSizeChange: (size: number) => void;
  onRowClick?: (investorId: string) => void; // ← thêm prop này
};

function StatusBadge({ status }: { status: string }) {
  const isActive = status === "ACTIVE" || status === "Active";
  return (
    <span className={isActive ? styles.badgeActive : styles.badgeInactive}>
      {isActive ? "Active" : "Inactive"}
    </span>
  );
}

function TruncatedCell({ text }: { text: string }) {
  const [tooltip, setTooltip] = useState<{ x: number; y: number } | null>(null);
  const ref = useRef<HTMLSpanElement>(null);
  const isOverflow = text.length > 28;

  return (
    <span
      ref={ref}
      className={styles.truncatedCell}
      onMouseEnter={(e) => {
        if (!isOverflow) return;
        const rect = (e.currentTarget as HTMLElement).getBoundingClientRect();
        setTooltip({ x: rect.left, y: rect.bottom + 4 });
      }}
      onMouseLeave={() => setTooltip(null)}
    >
      {text}
      {tooltip && (
        <span className={styles.tooltip} style={{ top: tooltip.y, left: tooltip.x }}>
          {text}
        </span>
      )}
    </span>
  );
}

const PAGE_SIZES = [10, 20, 50];

export default function SearchResults({
  investors, totalElements, totalPages, page, pageSize,
  state, searchParams, onPageChange, onPageSizeChange, onRowClick,
}: Props) {
  const [exporting, setExporting] = useState(false);

  const displayInvestors = searchParams.hasActiveAccountOnly
    ? investors.filter(inv => inv.activeAccounts > 0)
    : investors;

  const start = totalElements === 0 ? 0 : (page - 1) * pageSize + 1;
  const end = Math.min(page * pageSize, totalElements);

  const handleExport = async () => {
    setExporting(true);
    try {
      await exportInvestorsCSV(searchParams, totalElements);
    } finally {
      setExporting(false);
    }
  };

  return (
    <div className={styles.card} style={{ marginTop: 16 }}>
      <div className={styles.cardHeader} style={{ cursor: "default" }}>
        <span className={styles.cardTitle}>Search Results</span>
      </div>

      <div className={styles.tableWrapper}>
        {/* Export */}
        <div className={styles.exportRow}>
          {(state === "done" || state === "empty") && (
            <button
              className={styles.exportLink}
              onClick={handleExport}
              disabled={exporting || state === "empty"}
            >
              {exporting ? "Exporting…" : "Export All to CSV"}
            </button>
          )}
        </div>

        {/* Table */}
        <table className={styles.table}>
          <thead>
            <tr>
              <th>#</th>
              <th>Investor Name</th>
              <th>Status</th>
              <th>Date of Birth</th>
              <th>Postcode</th>
              <th style={{ textAlign: "center" }}>Active Account</th>
              <th>Email</th>
            </tr>
          </thead>
          <tbody>
            {state === "idle" && (
              <tr>
                <td colSpan={7} className={styles.emptyCell}>Click retrieve to get records</td>
              </tr>
            )}
            {state === "loading" && (
              <tr>
                <td colSpan={7} className={styles.emptyCell}>
                  <span className={styles.spinner} />
                </td>
              </tr>
            )}
            {state === "empty" && (
              <tr>
                <td colSpan={7} className={styles.emptyCell}>No records found</td>
              </tr>
            )}
            {state === "done" && displayInvestors.length === 0 && (
              <tr>
                <td colSpan={7} className={styles.emptyCell}>No records found</td>
              </tr>
            )}
            {state === "done" && displayInvestors.map((inv) => (
              <tr
                key={inv.id}
                className={styles.tableRow}
                onClick={() => onRowClick?.(inv.id)}
                style={onRowClick ? { cursor: "pointer" } : undefined}
              >
                <td>{inv.id}</td>
                <td><TruncatedCell text={inv.investorName} /></td>
                <td><StatusBadge status={inv.status} /></td>
                <td>{inv.dateOfBirth}</td>
                <td>{inv.postcode}</td>
                <td style={{ textAlign: "center" }}>
                  {inv.activeAccounts > 0 ? (
                    <div className={styles.activeCheckIcon}>
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" strokeWidth="4"
                        strokeLinecap="round" strokeLinejoin="round">
                        <polyline points="20 6 9 17 4 12" />
                      </svg>
                    </div>
                  ) : null}
                </td>
                <td><TruncatedCell text={inv.email} /></td>
              </tr>
            ))}
          </tbody>
        </table>

        {/* Pagination */}
        {state === "done" && totalElements > 0 && (
          <div className={styles.pagination}>
            <div className={styles.pageSizeSelect}>
              <span>Rows per page:</span>
              <select
                value={pageSize}
                onChange={(e) => onPageSizeChange(Number(e.target.value))}
                className={styles.pageSizeDropdown}
              >
                {PAGE_SIZES.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>

            <div className={styles.pageControls}>
              <button onClick={() => onPageChange(1)} disabled={page === 1} className={styles.pageBtn}>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <polyline points="11 17 6 12 11 7"/><polyline points="18 17 13 12 18 7"/>
                </svg>
              </button>
              <button onClick={() => onPageChange(page - 1)} disabled={page === 1} className={styles.pageBtn}>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <polyline points="15 18 9 12 15 6"/>
                </svg>
              </button>
              <span className={styles.pageInfo}>{page}</span>
              <span>of</span>
              <span>{totalPages}</span>
              <button onClick={() => onPageChange(page + 1)} disabled={page >= totalPages} className={styles.pageBtn}>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <polyline points="9 18 15 12 9 6"/>
                </svg>
              </button>
              <button onClick={() => onPageChange(totalPages)} disabled={page >= totalPages} className={styles.pageBtn}>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <polyline points="13 17 18 12 13 7"/><polyline points="6 17 11 12 6 7"/>
                </svg>
              </button>
            </div>

            <span className={styles.recordCount}>{start}–{end} of {totalElements} record(s)</span>
          </div>
        )}
      </div>
    </div>
  );
}