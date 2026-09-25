import styles from "./../investors/Investors.module.css";

type Props = {
  onCancel: () => void;
  onContinue: () => void;
};

export default function EmptySearchModal({ onCancel, onContinue }: Props) {
  return (
    <div className={styles.modalOverlay} onClick={onCancel}>
      <div className={styles.confirmPanel} onClick={(e) => e.stopPropagation()}>
        <h3 className={styles.confirmTitle}>Are you sure?</h3>
        <p className={styles.confirmMsg}>
          You haven't entered any search criteria. Retrieving all investors
          may take a while due to the large volume of records.
        </p>
        <p className={styles.confirmMsg}>Do you want to continue with the search?</p>
        <div className={styles.confirmActions}>
          <button className={styles.btnOutline} onClick={onCancel}>Cancel</button>
          <button className={styles.btnPrimary} onClick={onContinue}>Continue</button>
        </div>
      </div>
    </div>
  );
}