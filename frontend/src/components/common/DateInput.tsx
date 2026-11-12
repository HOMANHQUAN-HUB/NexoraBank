import { forwardRef } from "react";
import CalendarIcon from "../icons/CalendarIcon";
import styles from "../../pages/AddNewInvestor.module.css";

export const DateInput = forwardRef<HTMLInputElement, React.InputHTMLAttributes<HTMLInputElement> & { hasError?: boolean }>(
  ({ hasError, ...props }, ref) => (
    <div className={styles.dateInputWrap}>
      <input ref={ref} {...props} className={`${styles.input} ${hasError ? styles.inputError : ""}`} />
      <span className={styles.calIcon}><CalendarIcon /></span>
    </div>
  )
);