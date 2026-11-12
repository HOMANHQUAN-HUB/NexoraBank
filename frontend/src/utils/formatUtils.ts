export function fmt2(n: number): string { 
    return n.toFixed(2); 
}

export function fmt6(n: number): string { 
    return n.toFixed(6); 
}

export function fmtPct2(n: number): string { 
    return n.toFixed(2) + "%"; 
}

export function fmtPct6(n: number): string { 
    return n.toFixed(6) + "%"; 
}

export function fmtDate(s: string): string {
  if (!s) return "-";
  const [y, m, d] = s.split("-");
  return `${d}/${m}/${y}`;
}