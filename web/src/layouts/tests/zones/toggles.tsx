import { Switch } from "@components/shared/toggles";
import { useState } from "react";

export function ZoneToggle() {
  const [checked, setChecked] = useState(false);

  return (
    <div className="content-wrapper flex aictr jcctr">
      <div className="flex coll w-60 spbtw">
        <div className="text-xl">Toggle Button</div>
        <div>Status: {checked ? "On" : "Off"}</div>
      </div>
      <Switch
        className="switch-primary w-36 h-16 border-8"
        checked={checked}
        onInput={(e) => {
          setChecked(e.checked);
        }}
      />
    </div>
  );
}
