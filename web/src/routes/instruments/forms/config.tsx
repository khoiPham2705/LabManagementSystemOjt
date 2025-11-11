import type { I_FormSubmitCallback } from "@hooks/use-form";
import useForm from "@hooks/use-form";
import type { T_ConfigProps } from "@services/data/warehouse/type";
import { validateNotEmpty } from "@utils/validators";

const defaultValue: T_ConfigProps = {
  name: "",
  description: "",
  value: "",
};

export function useConfigForm(
  props: I_FormSubmitCallback<T_ConfigProps> & { defaultValue?: T_ConfigProps }
) {
  const form = useForm({
    defaultValues: props.defaultValue ?? defaultValue,
    handleSubmit: props.handleSubmit,

    transformers: {},
    validators: {
      name: [validateNotEmpty("Name")],
      description: [validateNotEmpty("Description")],
      value: [validateNotEmpty("Value")],
    },
  });

  return form;
}
