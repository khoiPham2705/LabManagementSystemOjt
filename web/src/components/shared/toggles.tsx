import { useEffect, useState } from "react";

type T_SwitchEvent = { checked: boolean };

type T_SwitchProps = Omit<React.ComponentProps<"button">, "onChange" | "onInput"> & {
  checked?: boolean;
  onChange?: (e: T_SwitchEvent) => void;
  onInput?: (e: T_SwitchEvent) => void;
};

export function Switch(props: T_SwitchProps) {
  const {
    className,
    type,
    checked: __C = false,
    onClick,
    onChange,
    onInput,
    ...rest
  } = props;

  const [checked, setChecked] = useState(__C);

  const clssStr = ["switch", className];
  if (checked) clssStr.push("checked");

  function handleClick(e: any) {
    if (rest.disabled) return;

    setChecked(!checked);
    if (onClick) onClick(e);
  }

  function handleCheckedChange() {
    if (onChange) onChange({ checked });
    if (onInput) onInput({ checked });
  }

  useEffect(() => {
    handleCheckedChange();
    console.log(checked);
  }, [checked]);

  return (
    <button {...rest} className={clssStr.join(" ")} onClick={handleClick}>
      <div className="ball"></div>
    </button>
  );
}
