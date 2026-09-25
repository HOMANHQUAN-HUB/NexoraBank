import styles from "./../../pages/AddNewInvestor.module.css";

type Props = {
  onStay: () => void; 
  onDiscard: () => void
};

export default function UnsavedDialogModal({ onStay, onDiscard }: Props) {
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
