import { format as dateFnsFormat, formatDistanceStrict as fnsFDS } from "date-fns";

export function format(date: string | Date, formatStr?: string) {
  try {
    formatStr = formatStr || "MM/dd/yyyy - hh:mm:ss";
    return dateFnsFormat(date, formatStr);
  } catch {
    return "-";
  }
}

export { compareAsc, isValid, formatDistanceStrict } from "date-fns";

export function calculateAge(dob: string) {
  if (!dob) {
    return 0;
  }

  const diffMs = Date.now() - new Date(dob).getTime();
  const ageDt = new Date(diffMs);

  return Math.abs(ageDt.getUTCFullYear() - 1970);
}
