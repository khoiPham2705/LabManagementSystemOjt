import type { I_FormSubmitCallback } from "@hooks/use-form";
import useForm from "@hooks/use-form";

import type { T_InstrumentProps } from "@services/data/warehouse/type";
import { validateNotEmpty } from "@utils/validators";

const defaultValues: T_InstrumentProps = {
  name: "",
  status: "",
  reagentIds: "",
  configurations: "",
};

export function useInstrumentForm(props: I_FormSubmitCallback<T_InstrumentProps>) {
  return useForm({
    defaultValues: props.defaultValues ?? defaultValues,
    handleSubmit: props.handleSubmit,
    transformers: {},
    validators: {
      name: [validateNotEmpty("Name")],
      status: [validateNotEmpty("Status")],
      reagentIds: [validateNotEmpty("Reagent")],
      configurations: [validateNotEmpty("Configuration")],
    },
  });
}
