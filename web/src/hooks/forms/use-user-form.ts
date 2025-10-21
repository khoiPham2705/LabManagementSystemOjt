import { format } from "date-fns";

import { removeSpaces } from "@utils/string";
import type { T_CreateUserProps } from "@services/data/iam/type";

import { useForm } from ".";
import type { I_FormSubmitCallback } from "./use-form";

const def: T_CreateUserProps = {
  fullName: "",
  dateOfBirth: "",
  gender: "",
  identifyNumber: "",
  phoneNumber: "",
  address: "",
  email: "",
  password: "",
  role: "",
};

function notBlank(fieldName = "Field") {
  return (v: string) => (v.length === 0 ? `${fieldName} must not be blank!` : "");
}

export default function useCreateUserForm(
  props: I_FormSubmitCallback<T_CreateUserProps> & { defaultValue?: T_CreateUserProps }
) {
  const form = useForm({
    defaultValues: props.defaultValue ?? def,
    validators: {
      phoneNumber: notBlank("Phone number"),
      fullName: notBlank("Full name"),
      address: notBlank("Home address"),
      identifyNumber: notBlank("Identify number"),
      dateOfBirth: notBlank("Date of Birth"),
      email: notBlank("Email Address"),
      password: notBlank("Password"),
      gender: notBlank("Gender"),
      role: notBlank("User Role"),
    },
    transformers: {
      phoneNumber: (v) => removeSpaces(v),
      dateOfBirth: (v) => format(v, "MM-dd-yyyy"),
      identifyNumber: (v) => removeSpaces(v),
    },
    ...props,
  });

  return form;
}
