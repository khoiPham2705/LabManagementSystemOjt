import { compareAsc, format, isValid } from "@utils/date";

const EMAIL_REGEX =
  /^(([^<>()[\]\\.,;:\s@"]+(\.[^<>()[\]\\.,;:\s@"]+)*)|.(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;

export function validateNotEmpty(fieldName: string) {
  return (value: string) => (value.length ? null : `${fieldName} is required`);
}

export function validateEmail(value: string) {
  const validEmail = String(value).toLowerCase().match(EMAIL_REGEX);

  if (!validEmail) {
    return "Email is invalid";
  }
}

export function validatePassword(value: string) {
  const HAS_CAP = value.match(/[A-Z]/g);
  const HAS_LOWER = value.match(/[a-z]/g);
  const HAS_NUM = value.match(/[0-9]/g);

  if (!HAS_CAP || !HAS_LOWER || !HAS_NUM) {
    return "Password must have at least 1 lower, 1 upper and 1 number";
  }

  if (value.length < 8) {
    return "Password is too short";
  }
}

function getDateFrom(date: string | Date) {
  return typeof date === "string" ? new Date(date) : date;
}

export function validateDateAfter(comp?: string | Date) {
  comp = comp ? getDateFrom(comp) : new Date();

  return (date: string | Date) => {
    date = getDateFrom(date);

    if (!isValid(date)) {
      return `Input date is empty or invalid`;
    }

    const i = compareAsc(date, comp);

    if (i < 1) {
      return `Input date must be after ${format(comp, "MM/dd/yyyy")}`;
    }

    return null;
  };
}
