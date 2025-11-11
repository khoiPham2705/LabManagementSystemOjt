import { format as dateFnsFormat, formatDistanceStrict as fnsFDS } from "date-fns";

export function format(date: string | Date, formatStr?: string) {
  formatStr = formatStr || "MM/dd/yyyy - hh:mm:ss";
  return dateFnsFormat(date, formatStr);
}

export { compareAsc, isValid, formatDistanceStrict } from "date-fns";

export function calculateAge(dob: string) {
  if (!dob) {
    return null;
  }

  const diffMs = Date.now() - new Date(dob).getTime();
  const ageDt = new Date(diffMs);

  return Math.abs(ageDt.getUTCFullYear() - 1970);
}
