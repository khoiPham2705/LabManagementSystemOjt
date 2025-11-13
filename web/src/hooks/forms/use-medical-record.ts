import type { I_FormSubmitCallback } from "@hooks/use-form";
import useForm from "@hooks/use-form";
import type { T_MedicalRecordProp } from "@services/data/patients/type";
import { validateNotEmpty } from "@utils/validators";

const defaultValues: T_MedicalRecordProp = {
  patientCode: "",
  visitDate: "",
  diagnosis: "",
  clinicalNotes: "",
};

export function useMedicalRecordForm(props: I_FormSubmitCallback<T_MedicalRecordProp>) {
  return useForm({
    defaultValues: props.defaultValues ?? defaultValues,
    handleSubmit: props.handleSubmit,
    transformers: {},
    validators: {
      patientCode: [validateNotEmpty("Patient Code")],
      visitDate: [validateNotEmpty("Visit Date")],
      diagnosis: [validateNotEmpty("Diagnosis")],
      clinicalNotes: [validateNotEmpty("Clinical Notes")],
    },
  });
}
