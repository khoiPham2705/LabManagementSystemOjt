import { Icon } from "@components/icons/google";

type T_TextInputProps = {
  label?: string;
  title?: string;
  error?: string;
  icon?: string;
  placeholder?: string;

  type?: React.HTMLInputTypeAttribute;
} & React.ComponentProps<"div">;

export function Input(props: T_TextInputProps) {
  const {
    label,
    title,
    error,
    icon,
    placeholder,
    className,
    type = "text",
    ...rest
  } = props;

  const clss = [""];
  clss.push(className || "");

  if (error) {
    clss.push("*:[.input]:input-error");
  }

  return (
    <div className={clss.join(" ")} {...rest}>
      <label htmlFor={title} className="text-sm ml-1 mb-1 inline-block">
        {label}
      </label>

      <div className="input h-11 outline-0! w-full field">
        <div className="flex aictr pl-1">{!icon || <Icon name={icon} />}</div>
        <input placeholder={placeholder} name={title} type={type} />
      </div>

      <div className="text-xs text-error pt-2">
        <span className="">{!error || "* " + error}</span>
      </div>
    </div>
  );
}
