import { format } from "date-fns";

import { removeSpaces } from "@utils/string";
import type { T_CreateUserProps } from "@services/data/iam/type";

import { useForm } from "./";
import type { I_FormSubmitCallback } from "./useForm";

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

export default function useCreateUserForm(
  props: I_FormSubmitCallback<T_CreateUserProps>
) {
  const form = useForm({
    defaultValues,
    validators: {},
    transformers: {
      phoneNumber: (v) => removeSpaces(v),
      dateOfBirth: (v) => format(v, "MM-dd-yyyy"),
      identifyNumber: (v) => removeSpaces(v),
    },
    ...props,
  });

  return form;
}
