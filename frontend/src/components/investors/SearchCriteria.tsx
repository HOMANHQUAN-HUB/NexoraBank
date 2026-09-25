import type { InvestorSearchParams } from "../../types/investor";
import { dateToStr, strToDate } from "../../utils/dateUtils";
import CalendarIcon from "../icons/CalendarIcon";
import { ChevronDownIcon, ChevronUpIcon } from "../icons/ChevronIcon";
import styles from "./Investors.module.css";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";

type Props = {
  params: InvestorSearchParams;
  onChange: (params: InvestorSearchParams) => void;
  onRetrieve: () => void;
  onClear: () => void;
  collapsed: boolean;
  onToggle: () => void;
};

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
        <span className={styles.chevron}>{collapsed ? <ChevronDownIcon /> : <ChevronUpIcon />}</span>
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
                  <DatePicker
                    portalId="root-portal"
                    selected={strToDate(params.dobFrom)}
                    onChange={(date: Date | null) => set("dobFrom", dateToStr(date))}
                    dateFormat="dd/MM/yyyy"
                    placeholderText="dd/MM/yyyy"
                    showMonthDropdown
                    showYearDropdown
                    dropdownMode="select"        // dropdown chọn tháng/năm thay vì scroll
                    yearDropdownItemNumber={80}  // hiện 80 năm
                    scrollableYearDropdown
                    className={styles.input}
                    maxDate={strToDate(params.dobTo) ?? undefined}
                  />
                  <span className={styles.calIcon}><CalendarIcon /></span>
                </div>
                <span className={styles.dateTo}>to</span>
                <div className={styles.dateInputWrap}>
                  <DatePicker
                    portalId="root-portal"
                    selected={strToDate(params.dobTo)}
                    onChange={(date: Date | null) => set("dobTo", dateToStr(date))}
                    dateFormat="dd/MM/yyyy"
                    placeholderText="dd/MM/yyyy"
                    showMonthDropdown
                    showYearDropdown
                    dropdownMode="select"
                    yearDropdownItemNumber={80}
                    scrollableYearDropdown
                    className={styles.input}
                    minDate={strToDate(params.dobFrom) ?? undefined}
                  />
                  <span className={styles.calIcon}><CalendarIcon /></span>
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