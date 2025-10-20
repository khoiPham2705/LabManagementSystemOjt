import { format as fm } from "date-fns";

export function format(d: string) {
  return fm(d, "dd/MM/yyyy");
}

export function calculateAge(dob: string) {
  if (!dob) {
    return null;
  }

  const diffMs = Date.now() - new Date(dob).getTime();
  const ageDt = new Date(diffMs);

  return Math.abs(ageDt.getUTCFullYear() - 1970);
}
