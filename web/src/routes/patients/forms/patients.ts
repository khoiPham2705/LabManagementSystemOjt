import useForm, { type I_FormSubmitCallback } from "@hooks/use-form";

import { validateNotEmpty } from "@utils/validators";
import { removeSpaces } from "@utils/string";

import type { T_PatientProps } from "@services/data/patients/type";

const defaultValues: T_PatientProps = {
  fullName: "",
  dateOfBirth: "",
  gender: "",
  email: "",
  phone: "",
  address: "",
};

export function usePatientForm(
  props: I_FormSubmitCallback<T_PatientProps> & { defaultValues?: T_PatientProps }
) {
  const form = useForm({
    defaultValues: props.defaultValues ?? defaultValues,
    transformers: {
      phone: removeSpaces,
    },

    validators: {
      fullName: [validateNotEmpty("Full name")],
      dateOfBirth: [validateNotEmpty("Date of birth")],
      gender: [validateNotEmpty("Gender")],
      email: [validateNotEmpty("Email")],
      phone: [validateNotEmpty("Phone")],
      address: [validateNotEmpty("Address")],
    },

    handleSubmit: props.handleSubmit,
  });

  return form;
}
