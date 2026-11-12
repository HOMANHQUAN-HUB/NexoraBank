type Props = {
  message: string;
  onRetry: () => void;
};

export function PageError({ message, onRetry }: Props) {
  return (
    <div style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", flex: 1, gap: 12 }}>
      <span style={{ color: "#dc2626", fontSize: 14 }}>{message}</span>
      <button onClick={onRetry} style={{ padding: "6px 16px", border: "1px solid #d1d5db", borderRadius: 6, cursor: "pointer", fontSize: 13 }}>
        Retry
      </button>
    </div>
  );
}