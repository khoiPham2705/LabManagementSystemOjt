import type { T_ReagentProps } from "@services/data/reagents/type";

import useForm from "./use-form";
import type { I_FormSubmitCallback } from "./use-form";

import { validateDateAfter, validateNotEmpty } from "@utils/validators";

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
    validators: {
      name: [validateNotEmpty("Name")],
      description: [validateNotEmpty("Description")],
      catalogNumber: [validateNotEmpty("Catalog number")],
      manufacturer: [validateNotEmpty("Manufacturer")],
      lotNumber: [validateNotEmpty("Lot number")],
      expirationDate: [validateNotEmpty("Expiration date"), validateDateAfter()],
    },
    transformers: {},
    ...props,
  });

  return form;
}
