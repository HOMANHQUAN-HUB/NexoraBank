import type { InvestorSearchParams } from "../../types/investor";
import styles from "./Investors.module.css";

type Props = {
  params: InvestorSearchParams;
  onChange: (params: InvestorSearchParams) => void;
  onRetrieve: () => void;
  onClear: () => void;
  collapsed: boolean;
  onToggle: () => void;
};

const CALENDAR_ICON = (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <rect x="3" y="4" width="18" height="18" rx="2" />
    <line x1="16" y1="2" x2="16" y2="6" />
    <line x1="8" y1="2" x2="8" y2="6" />
    <line x1="3" y1="10" x2="21" y2="10" />
  </svg>
);

const CHEVRON_DOWN = (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
    <polyline points="6 9 12 15 18 9" />
  </svg>
);

const CHEVRON_UP = (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
    <polyline points="18 15 12 9 6 15" />
  </svg>
);

export default function SearchCriteria({ params, onChange, onRetrieve, onClear, collapsed, onToggle }: Props) {
  const set = (key: keyof InvestorSearchParams, value: string | boolean) =>
    onChange({ ...params, [key]: value });

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === "Enter") onRetrieve();
  };

  return (
    <div className={styles.card}>
      <div className={styles.cardHeader} onClick={onToggle}>
        <span className={styles.cardTitle}>Search Criteria</span>
        <span className={styles.chevron}>{collapsed ? CHEVRON_DOWN : CHEVRON_UP}</span>
      </div>

      {!collapsed && (
        <div className={styles.criteriaBody}>
          {/* Row 1 */}
          <div className={styles.criteriaGrid}>
            <div className={styles.fieldGroup}>
              <label className={styles.fieldLabel}>Investor Id</label>
              <input
                className={styles.input}
                value={params.investorId ?? ""}
                onChange={(e) => set("investorId", e.target.value)}
                onKeyDown={handleKeyDown}
                placeholder=""
              />
            </div>

            <div className={styles.fieldGroup}>
              <label className={styles.fieldLabel}>Investor Name</label>
              <input
                className={styles.input}
                value={params.investorName ?? ""}
                onChange={(e) => set("investorName", e.target.value)}
                onKeyDown={handleKeyDown}
                placeholder=""
              />
            </div>

            <div className={styles.fieldGroup}>
              <label className={styles.fieldLabel}>Investor Status</label>
              <div className={styles.selectWrap}>
                <select
                  className={styles.select}
                  value={params.investorStatus ?? "All"}
                  onChange={(e) => set("investorStatus", e.target.value)}
                >
                  <option value="All">All</option>
                  <option value="Active">Active</option>
                  <option value="Inactive">Inactive</option>
                </select>
                <span className={styles.selectChevron}>
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                    <polyline points="6 9 12 15 18 9" />
                  </svg>
                </span>
              </div>
            </div>
          </div>

          {/* Row 2 */}
          <div className={styles.criteriaGrid}>
            <div className={styles.fieldGroup}>
              <label className={styles.fieldLabel}>Investor Account Id</label>
              <input
                className={styles.input}
                value={params.investorAccountId ?? ""}
                onChange={(e) => set("investorAccountId", e.target.value)}
                onKeyDown={handleKeyDown}
              />
            </div>

            <div className={styles.fieldGroup}>
              <label className={styles.fieldLabel}>Date of Birth</label>
              <div className={styles.dateRange}>
                <div className={styles.dateInputWrap}>
                  <input
                    className={styles.input}
                    type="text"
                    placeholder="dd/mm/yyyy"
                    value={params.dobFrom ?? ""}
                    onChange={(e) => set("dobFrom", e.target.value)}
                    onKeyDown={handleKeyDown}
                  />
                  <span className={styles.calIcon}>{CALENDAR_ICON}</span>
                </div>
                <span className={styles.dateTo}>to</span>
                <div className={styles.dateInputWrap}>
                  <input
                    className={styles.input}
                    type="text"
                    placeholder="dd/mm/yyyy"
                    value={params.dobTo ?? ""}
                    onChange={(e) => set("dobTo", e.target.value)}
                    onKeyDown={handleKeyDown}
                  />
                  <span className={styles.calIcon}>{CALENDAR_ICON}</span>
                </div>
              </div>
            </div>

            <div className={styles.fieldGroup} style={{ justifyContent: "flex-end", paddingTop: "24px" }}>
              <label className={styles.checkboxLabel}>
                <input
                  type="checkbox"
                  className={styles.checkbox}
                  checked={params.hasActiveAccountOnly ?? false}
                  onChange={(e) => set("hasActiveAccountOnly", e.target.checked)}
                />
                <span>Has Active Account Only</span>
              </label>
            </div>
          </div>

          {/* Row 3: Email + Postcode */}
          <div className={styles.criteriaGrid}>
            <div className={styles.fieldGroup}>
              <label className={styles.fieldLabel}>Email</label>
              <input
                className={styles.input}
                value={params.email ?? ""}
                onChange={(e) => set("email", e.target.value)}
                onKeyDown={handleKeyDown}
              />
            </div>
            <div className={styles.fieldGroup}>
              <label className={styles.fieldLabel}>Postcode</label>
              <input
                className={styles.input}
                value={params.postcode ?? ""}
                onChange={(e) => set("postcode", e.target.value)}
                onKeyDown={handleKeyDown}
              />
            </div>
            <div className={styles.fieldGroup} />
          </div>

          {/* Actions */}
          <div className={styles.criteriaActions}>
            <button className={styles.btnOutline} onClick={onClear}>Clear</button>
            <button className={styles.btnPrimary} onClick={onRetrieve}>Retrieve</button>
          </div>
        </div>
      )}
    </div>
  );
}