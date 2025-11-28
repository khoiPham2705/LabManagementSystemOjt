import type { I_FormSubmitCallback } from "@hooks/use-form";
import useForm from "@hooks/use-form";

const defaultValues = {
  patientCode: "",
  medicalRecordCode: "",
};

export function useTestOrderForm(props: I_FormSubmitCallback<typeof defaultValues>) {
  return useForm({
    defaultValues: props.defaultValues ?? defaultValues,
    handleSubmit: props.handleSubmit,

    transformers: {},
    validators: {},
  });
}
