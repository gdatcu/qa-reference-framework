/**
 * Reads a money amount from text such as "Total: RON 61.04" or "€1.90".
 * Only the number is compared: currency symbols and spacing differ between browsers' Intl data.
 */
export function amount(text: string, label?: string): number {
  const source = label ? text.slice(text.lastIndexOf(`${label}:`)) : text;
  const match = source.match(/(\d[\d,]*(?:\.\d+)?)/);
  if (!match) throw new Error(`No amount found in "${text}"${label ? ` after "${label}:"` : ''}`);
  return Number(match[1].replace(/,/g, ''));
}
