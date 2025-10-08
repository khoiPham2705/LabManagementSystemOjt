import { Icon } from "@components/icons/google";

export type T_InputProps = {
  icon?: string;
  placeholder?: string;

  type?: React.HTMLInputTypeAttribute;

  onChange?: React.ChangeEventHandler;
  onInput?: React.FormEventHandler;
  onValue?: (value: string) => void;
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
    type = "text",
    ...rest
  } = props;

  const clss = [""];
  clss.push(className || "");

  if (error) {
    clss.push("*:[.input]:input-error");
  }

  function handleChange(e: any) {
    handleValue(e);

    if (!onChange) return;
    onChange(e);
  }

  function handleInput(e: any) {
    handleValue(e);

    if (!onInput) return;
    onInput(e);
  }

  function handleValue(e: any) {
    if (!onValue) return;
    onValue(e.target.value);
  }

  return (
    <div className={clss.join(" ")} {...rest}>
      <label htmlFor={title} className="text-sm ml-1 mb-1 inline-block">
        {label}
      </label>

      <div className="input h-11 outline-0! w-full field shadow-md">
        <div className="flex aictr pl-1">{!icon || <Icon name={icon} />}</div>
        <input
          placeholder={placeholder}
          name={title}
          type={type}
          onChange={handleChange}
          onInput={handleInput}
        />
      </div>

      <div className="text-xs text-error pt-2">
        <span className="">{!error || "* " + error}</span>
      </div>
    </div>
  );
}
