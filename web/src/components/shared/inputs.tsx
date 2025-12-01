import { Icon } from "@components/icons/google";
import { useState } from "react";

export type T_InputProps = {
  icon?: string;
  placeholder?: string;

  type?: React.HTMLInputTypeAttribute;

  onChange?: React.ChangeEventHandler;
  onInput?: React.FormEventHandler;
  onValue?: (value: string) => void;
  value?: string;
  readOnly?: boolean;
} & Omit<React.ComponentProps<"div">, "onChange" | "onInput">;

type T_TextInputProps = T_InputProps & {
  label?: string;
  title?: string;
  error?: string;
};

export function Input(props: T_TextInputProps) {
  const {
    label,
    title,
    error,
    icon,
    placeholder,
    className,
    onChange,
    onInput,
    onValue,
    readOnly,
    value: _value,
    type = "text",
    ...rest
  } = props;

  const [value, setValue] = useState(_value ?? "");

  const clss = [""];
  clss.push(className || "");

  if (error) {
    clss.push("*:[.input]:input-error");
  }

  function handleChange(e: any) {
    handleValue(e.target.value);

    if (!onChange) return;
    onChange(e);
  }

  function handleInput(e: any) {
    handleValue(e.target.value);

    if (!onInput) return;
    onInput(e);
  }

  function handleValue(v: string) {
    setValue(v);

    if (!onValue) return;
    onValue(v);
  }

  return (
    <div className={clss.join(" ")} {...rest}>
      <label htmlFor={title} className="mb-1 inline-block opacity-65">
        {label}
      </label>

      <div className="input h-11 outline-0! w-full field bg-transparent shadow-xs">
        <div className="flex aictr pl-1">{!icon || <Icon name={icon} />}</div>
        <input
          placeholder={placeholder}
          name={title}
          type={type}
          onChange={handleChange}
          onInput={handleInput}
          value={value}
          readOnly={readOnly}
        />
      </div>

      <div className="text-xs text-error pt-2">
        <span className="">{!error || "* " + error}</span>
      </div>
    </div>
  );
}
