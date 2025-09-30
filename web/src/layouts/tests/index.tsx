import { useState } from "react";

import { ZoneButtons } from "./zones/buttons";
import { ZoneToggle } from "./zones/toggles";

export default function TestZonePage() {
  const [cur, setCur] = useState("");

  const FUNCS = [ZoneButtons, ZoneToggle];
  const FUNC = FUNCS.find((a) => a.name === cur);

  return (
    <>
      <div className="fixed top-0 left-0 w-full py-8 bg-base-200">
        <div className="text-2xl font-bold text-center">
          {"Test for "}
          <select onInput={(e: any) => setCur(e.target.value)}>
            {FUNCS.map((m) => (
              <option value={m.name}>{m.name}</option>
            ))}
          </select>
        </div>
      </div>

      {!FUNC || <FUNC />}
    </>
  );
}
