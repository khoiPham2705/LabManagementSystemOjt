import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";
import { useState } from "react";

export default function FilterButton() {
  return (
    <>
      <Button
        className="rounded-field"
        popoverTarget="popover-1"
        style={{ anchorName: "--anchor-3" } as React.CSSProperties}
      >
        <Icon name="filter_list" />
        Filter
      </Button>
      <ul
        className="dropdown menu bg-base-200 rounded-field min-w-60"
        popover="auto"
        id="popover-1"
        style={{ positionAnchor: "--anchor-3" } as React.CSSProperties}
      >
        <h2 className="menu-title">Gender</h2>

        <Checkbox label="Male" />
        <Checkbox label="Female" />

        <h2 className="menu-title">Role</h2>
        <Checkbox label="Administator" />
      </ul>
    </>
  );
}

type T_CheckboxProps = {
  label?: string;
  name?: string;
};

function Checkbox(props: T_CheckboxProps) {
  const [checked, setChecked] = useState(false);
  const { label, name } = props;

  function toggle() {
    setChecked((c) => !c);
  }

  const clss = ["flex btn text-left border-none!"];
  if (checked) {
    clss.push("btn-active");
  }

  return (
    <div className={clss.join(" ")} onClick={toggle}>
      <label htmlFor={label} className="flex-1">
        {label}
      </label>
      <input
        type="checkbox"
        name={name}
        className="checkbox checkbox-sm"
        defaultChecked={checked}
      />
    </div>
  );
}
