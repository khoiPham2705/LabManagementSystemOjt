import { useState } from "react";

export type T_ValidField = Record<string, string>;

export type T_StateInfo = {
  onValue: (value: string) => void;
  error: string;
  value: string;
};

export type I_StringTransformer<V = any> = (rawValue: string) => V;
export type T_Validator<T> = ((value: T) => string | null)[];

export type T_FieldError<T extends T_ValidField> = Partial<
  Record<keyof T, string | null>
>;

export interface I_FormSubmitCallback<T> {
  handleSubmit?: (value: T) => Promise<void>;
  defaultValues?: T;
}

export interface T_UseFormData<T extends T_ValidField> {
  register<K extends keyof T>(name: K): T_StateInfo;
  submit(): Promise<void>;

  setError: (props: T_FieldError<T>) => void;

  loading: boolean;
}

export type T_UseFormProps<T extends T_ValidField> = {
  defaultValues: T;
  transformers: Partial<Record<keyof T, I_StringTransformer<T[keyof T]>>>;
  validators: Partial<Record<keyof T, T_Validator<T[keyof T]>>>;
} & I_FormSubmitCallback<T>;

export default function useForm<T extends T_ValidField>(
  props: T_UseFormProps<T>
): T_UseFormData<T> {
  const { defaultValues, transformers, validators } = props;

  const [__states, setStates] = useState<T>(defaultValues);
  const [error, setError] = useState<T_FieldError<T>>({});
  const [loading, setLoading] = useState(false);

  function changeValue<K extends keyof T>(name: K, value: T[K]) {
    // console.log("Changing value of", name, "to", value);

    setStates((val) => {
      const old = { ...val };
      old[name] = value;
      return old;
    });
  }

  function getValueChange(name: keyof T) {
    return (rawValue: string) => {
      let value = rawValue as T[keyof T];

      if (transformers[name]) {
        // console.log("Found transformer for", name);

        value = transformers[name](rawValue);
      }

      changeValue(name, value);
    };
  }

  function register(name: keyof T): T_StateInfo {
    return {
      onValue: getValueChange(name),
      error: error[name] ?? "",
      value: __states[name],
    };
  }

  function validate() {
    let valid = true;
    const nlist = { ...error };

    for (const field in validators) {
      // console.log("Validating", field);

      const valList = validators[field] ?? [];

      let error = null;

      for (const func of valList) {
        error = func(__states[field]);
        if (!error) continue;

        valid = false;
        break;
      }

      nlist[field] = error;
    }

    setError(nlist);
    return valid;
  }

  async function submit() {
    if (!props.handleSubmit) return;

    const valid = validate();
    if (!valid) {
      return;
    }

    try {
      setLoading(true);
      await props.handleSubmit(__states);
    } catch (err) {
      throw err;
    } finally {
      setLoading(false);
    }
  }

  const data = { register, submit, loading, setError };
  return data;
}
