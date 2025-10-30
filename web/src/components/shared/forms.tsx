import { Icon } from "@components/icons/google";
import { useState } from "react";

type T_FieldValidData = Record<string, any>;

type T_Validator<T> = (value: T[keyof T]) => string | null | undefined;

type T_FieldOptions<T extends T_FieldValidData> = {
  [K in keyof T]?: {
    icon?: string;
    label?: string;
    placeholder?: string;
    type?: "text" | "password" | "date";

    onInput?: (value: T[K]) => void;

    validators?: T_Validator<T>[];
  };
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

  onSubmitAsync(props: { state: T_FieldsState<T> }): Promise<void>;

  onBeforeSubmit?: () => void;
  onAfterSubmit?: () => void;
};

export function useFormFields<T extends T_FieldValidData>(props: T_FormProps<T>) {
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
  const [showError, setShowError] = useState(false);

  function updateValue<E extends keyof T>(name: E, value: T[E]) {
    setShowError(false);

    setFieldsState((oldState) => {
      const newState = { ...oldState };
      newState[name].value = value;
      newState[name].error = null;

      const validators = options[name]?.validators;

      if (!validators) {
        return newState;
      }

      for (const validator of validators) {
        const error = validator(value);
        if (!error) continue;

        newState[name].error = error;
        // break;
      }

      return newState;
    });
  }

  function allFieldsAreValid() {
    for (const field of fieldNames) {
      if (fieldsState[field].error) {
        return false;
      }
    }

    return true;
  }

  async function submit() {
    if (!onSubmitAsync) {
      return;
    }

    setShowError(true);

    if (!allFieldsAreValid()) {
      return;
    }

    try {
      onBeforeSubmit();
      setLoading(true);
      await onSubmitAsync({ state: fieldsState });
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

        const clss = ["input input-md h-12 w-full outline-none!"];
        const hasError = state.error && showError;

        if (hasError) {
          clss.push("input-error");
        }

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
                placeholder={field.placeholder}
              />
            </div>

            {!hasError || <div className="text-error my-2 text-sm">* {state.error}</div>}
          </div>
        );
      })}
    </div>
  );

  return { Component: render, state: fieldsState, submit, loading };
}
