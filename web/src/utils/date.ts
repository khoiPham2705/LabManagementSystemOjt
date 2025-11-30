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

export function parseGMTOffset(gmtString: string): number {
  const sign = gmtString[0] === "-" ? -1 : 1;
  const hours = parseInt(gmtString.slice(1, 3), 10);
  const minutes = parseInt(gmtString.slice(3, 5), 10);
  return sign * (hours * 60 + minutes);
}

export function getLocalTimeAtGMT(gmtString: string): Date {
  const now = new Date();
  const localOffset = now.getTimezoneOffset();
  const utcTime = new Date(now.getTime() + localOffset * 60000);
  const targetOffset = parseGMTOffset(gmtString);
  const targetTime = new Date(utcTime.getTime() + targetOffset * 60000);
  return targetTime;
}

export function gmtIsLocal(gmtString: string): boolean {
  const localOffset = new Date().getTimezoneOffset();
  const gmtOffset = parseGMTOffset(gmtString);
  return gmtOffset === -localOffset;
}
