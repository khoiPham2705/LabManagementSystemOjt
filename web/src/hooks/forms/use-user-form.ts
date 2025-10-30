import { format } from "date-fns";

import type { T_CreateUserProps, T_EditUserProps } from "@services/data/iam/type";

import { validateNotEmpty } from "@utils/validators";
import { removeSpaces } from "@utils/string";

import type { I_FormSubmitCallback } from "./use-form";
import { useForm } from ".";

const defaultValues: T_CreateUserProps = {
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

export function useCreateUserForm(props: I_FormSubmitCallback<T_CreateUserProps>) {
  const form = useForm({
    defaultValues,
    validators: {
      phoneNumber: [validateNotEmpty("Phone number")],
      fullName: [validateNotEmpty("Full name")],
      address: [validateNotEmpty("Home address")],
      identifyNumber: [validateNotEmpty("Identify number")],
      dateOfBirth: [validateNotEmpty("Date of Birth")],
      email: [validateNotEmpty("Email address")],
      password: [validateNotEmpty("Password")],
      gender: [validateNotEmpty("Gender")],
      role: [validateNotEmpty("User Role")],
    },
    transformers: {
      phoneNumber: (v) => removeSpaces(v),
      dateOfBirth: (v) => format(v, "yyyy-MM-dd"),
      identifyNumber: (v) => removeSpaces(v),
    },
    ...props,
  });

  return form;
}

export function useEditUserForm(
  props: I_FormSubmitCallback<T_EditUserProps> & { values: T_EditUserProps }
) {
  console.log(props.values);

  const form = useForm({
    defaultValues: props.values,
    validators: {
      phoneNumber: [validateNotEmpty("Phone number")],
      fullName: [validateNotEmpty("Full name")],
      address: [validateNotEmpty("Home address")],
      identifyNumber: [validateNotEmpty("Identify number")],
      dateOfBirth: [validateNotEmpty("Date of Birth")],
      email: [validateNotEmpty("Email address")],
      gender: [validateNotEmpty("Gender")],
      roleId: [validateNotEmpty("User Role")],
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
