import type { T_ReagentProps } from "@services/data/reagents/type";
import type { I_FormSubmitCallback } from "./use-form";
import useForm from "./use-form";

const defaultValues: T_ReagentProps = {
  name: "",
  description: "",
  catalogNumber: "",
  manufacturer: "",
  lotNumber: "",
  expirationDate: "",
};

export default function useCreateReagent(props: I_FormSubmitCallback<T_ReagentProps>) {
  const form = useForm({
    defaultValues,
    validators: {},
    transformers: {},
    ...props,
  });

  return form;
}
