import { useState } from "react";
import styles from "../../pages/InvestorAccountMaintenance.module.css";
import CopyableIdIcon from "../icons/CopyableIdIcon";

type CopyableIdProps = {
  label: string;
  id: string;
};

export function CopyableId({ label, id }: CopyableIdProps) {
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
        <CopyableIdIcon/>
      </button>
      {copied && <span className={styles.copiedBadge}>Id Copied!</span>}
    </div>
  );
}