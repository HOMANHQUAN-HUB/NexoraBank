import { useState } from "react";
import { useNavigate } from "react-router-dom";
import styles from "./Investors.module.css";

type Props = {
  onClose: () => void;
};

const PRODUCT_TYPES = ["Managed Fund", "Superannuation", "Term Deposit", "Cash Account"];

export default function AddNewInvestorModal({ onClose }: Props) {
  const [productType, setProductType] = useState("");
  const navigate = useNavigate();

  const handleNext = () => {
    if (!productType) return;
    onClose();
    navigate("/investors/add", { state: { productType, investorType: "Individual" } });
  };

  return (
    <div className={styles.modalOverlay} onClick={onClose}>
      <div className={styles.modalPanel} onClick={(e) => e.stopPropagation()}>
        <div className={styles.modalHeader}>
          <h2 className={styles.modalTitle}>Add New Investor</h2>
          <button className={styles.modalClose} onClick={onClose}>
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
              <line x1="18" y1="6" x2="6" y2="18" />
              <line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div className={styles.modalBody}>
          <div className={styles.fieldGroup}>
            <label className={styles.fieldLabel}>
              Product Type <span className={styles.required}>*</span>
            </label>
            <div className={styles.selectWrap}>
              <select
                className={`${styles.select} ${!productType ? styles.selectPlaceholder : ""}`}
                value={productType}
                onChange={(e) => setProductType(e.target.value)}
              >
                <option value="" disabled>Select</option>
                {PRODUCT_TYPES.map((t) => (
                  <option key={t} value={t}>{t}</option>
                ))}
              </select>
              <span className={styles.selectChevron}>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <polyline points="6 9 12 15 18 9" />
                </svg>
              </span>
            </div>
          </div>

          <div className={styles.fieldGroup} style={{ marginTop: 20 }}>
            <label className={styles.fieldLabel}>Investor Type</label>
            <p className={styles.staticValue}>Individual</p>
          </div>
        </div>

        <div className={styles.modalFooter}>
          <button className={styles.btnOutline} onClick={onClose}>Cancel</button>
          <button
            className={styles.btnPrimary}
            onClick={handleNext}
            disabled={!productType}
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
}