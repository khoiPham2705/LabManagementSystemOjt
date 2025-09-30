import { Icon } from "@components/icons/google";
import { useEffect, useState } from "react";

type T_FieldValidData = Record<string, any>;

type T_FieldOptions<T extends T_FieldValidData> = {
  [K in keyof T]:
    | {
        icon?: string;
        label?: string;
        placeholder?: string;
        type?: "text" | "password";

        onInput?: (value: T[K]) => void;

        validator?: (value: T[K]) => string | null | undefined;
      }
    | undefined;
};

type T_FieldsState<T> = {
  [E in keyof T]: {
    value: T[E];
    error: string | null;
  };
};

function formOptions<T>(params: T) {
  const options = {} as T_FieldsState<T>;

  for (const name in params) {
    // TODO: Type issue, please seek guidance from the Type God!
    (options[name] as any) = {
      value: options[name],
      error: null,
    };
  }

  return options;
}

type T_FormProps<T extends T_FieldValidData> = {
  fields: T;
  options: T_FieldOptions<T>;

  onSubmitAsync(props: { value: T_FieldsState<T> }): Promise<void>;

  onBeforeSubmit?: () => void;
  onAfterSubmit?: () => void;
};

export default function useFormFields<T extends T_FieldValidData>(props: T_FormProps<T>) {
  const {
    fields,
    options,
    onSubmitAsync,
    onBeforeSubmit = () => undefined,
    onAfterSubmit = () => undefined,
  } = props;

  const fieldNames = Object.keys(fields);

  const [fieldsState, setFieldsState] = useState(formOptions(fields));
  const [loading, setLoading] = useState(false);

  function updateValue<E extends keyof T>(name: E, value: T[E]) {
    setFieldsState((oldState) => {
      const newState = { ...oldState };
      newState[name].value = value;

      const validator = options[name]?.validator;
      if (validator) {
        newState[name].error = validator(value) ?? null;
      }

      return newState;
    });
  }

  async function submit() {
    if (!onSubmitAsync) return;

    try {
      onBeforeSubmit();
      setLoading(true);
      await onSubmitAsync({ value: fieldsState });
      onAfterSubmit();
    } catch (err) {
    } finally {
      setLoading(false);
    }
  }

  const render = (
    <div className="flex coll gap-4">
      {fieldNames.map((fieldName, index) => {
        const field = options[fieldName] ?? {};

        const state = fieldsState[fieldName];

        const onInput = (e: any) => {
          const target = e.target as HTMLInputElement;
          updateValue(fieldName, target.value as any);

          if (!field.onInput) return;
          field.onInput(e);
        };

        const clss = ["input input-md h-14 w-full outline-none! "];

        if (state.error) clss.push("input-error");

        return (
          <div className="w-full" key={index}>
            <label htmlFor={fieldName} className="block text-sm py-2">
              {field.label}
            </label>
            <div className={clss.join(" ")}>
              {!field.icon || <Icon name={field.icon} />}
              <input
                type={field.type || "text"}
                name={fieldName}
                onInput={onInput}
                value={state.value}
                disabled={loading}
              />
            </div>

            {!state.error || <div className="text-error my-2">* {state.error}</div>}
          </div>
        );
      })}
    </div>
  );

  return { Component: render, state: fieldsState, submit, loading };
}
