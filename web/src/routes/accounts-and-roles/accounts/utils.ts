import type { T_CreateUserProps, T_UserDetails } from "@services/data/iam/type";
import { format as fm } from "@utils/date";

export function format(d: string) {
  return fm(d, "dd/MM/yyyy");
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
