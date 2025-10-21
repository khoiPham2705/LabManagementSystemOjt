import type { T_CreateUserProps, T_UserDetails } from "@services/data/iam/type";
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

export function getDefaultValueFromUser(user: T_UserDetails): T_CreateUserProps {
  return {
    fullName: user.fullName,
    dateOfBirth: user.dateOfBirth,
    gender: user.gender,

    identifyNumber: user.identifyNumber,
    phoneNumber: user.phoneNumber,

    address: user.address,

    email: user.email,
    password: "********",
    role: user.role?.id ?? "",
  };
}
