import type { T_ReagentProps } from "@services/data/reagents/type";

import useForm from "../use-form";
import type { I_FormSubmitCallback } from "../use-form";

import { validateDateAfter, validateNotEmpty } from "@utils/validators";

const defaultValues: T_ReagentProps = {
  name: "",
  description: "",
  catalogNumberId: "",
  manufacturerId: "",
  lotNumberId: "",
  expirationDate: "",
  vendorId: "",
};

export function useReagents(
  props: I_FormSubmitCallback<T_ReagentProps> & { value?: T_ReagentProps }
) {
  const form = useForm({
    defaultValues: props.value ?? defaultValues,
    validators: {
      name: [validateNotEmpty("Name")],
      description: [validateNotEmpty("Description")],
      catalogNumberId: [validateNotEmpty("Catalog number")],
      manufacturerId: [validateNotEmpty("Manufacturer")],
      lotNumberId: [validateNotEmpty("Lot number")],
      vendorId: [validateNotEmpty("Lot number")],
      expirationDate: [validateDateAfter()],
    },
    transformers: {
      expirationDate: (v) => {
        console.log(v);

        return v;
      },
    },
    ...props,
  });

  return form;
}
