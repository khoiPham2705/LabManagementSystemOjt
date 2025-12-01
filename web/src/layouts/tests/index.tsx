import { useState } from "react";

import { ZoneButtons } from "./zones/buttons";
import { ZoneToggle } from "./zones/toggles";
import { AppHeader } from "@utils/header";
import ZoneSelect from "./zones/select";

export default function TestZonePage() {
  const FUNCS = [ZoneButtons, ZoneToggle, ZoneSelect];

  const [cur, setCur] = useState(FUNCS[0].name);
  const FUNC = FUNCS.find((a) => a.name === cur);

  return (
    <div className="content-wrapper relative">
      <AppHeader title={"dev_zone"} />

      <div className="absolute top-0 left-0 w-full py-4 bg-base-200">
        <div className="flex aictr jcctr gap-4">
          <div className="text-xl font-bold text-center">{"Select a test zone: "}</div>
          <select
            onInput={(e: any) => setCur(e.target.value)}
            className="select select-lg select-primary"
          >
            {FUNCS.map((m) => (
              <option value={m.name} className="option">
                {m.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {!FUNC || <FUNC />}
    </div>
  );
}
