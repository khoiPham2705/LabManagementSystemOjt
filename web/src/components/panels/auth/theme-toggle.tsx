import { useEffect, useState } from "react";

import { Button } from "@components/shared/buttons";
import { useSettings } from "@services/settings/context";

const ICON: Record<string, string> = {
  dark: "dark_mode",
  light: "light_mode",
  "lab-dark": "dark_mode",
  "lab-light": "light_mode",
  "modern-light": "airwave",
  "coffee-dark": "coffee",
  "nature-light": "temp_preferences_eco",
};

export default function ToggleTheme() {
  const settings = useSettings();
  const config = settings.get("app_theme")!;
  const options = config.getOptions();

  const [local, setLocal] = useState(config.getValue());
  useEffect(() => config.setValue(local), [local]);

  const cur = options.find((o) => o.value === local);

  return (
    <div className="text-center">
      <div className="my-2 text-sm text-base-content/50">Color theme: {cur?.name}</div>

      <div className="*:btn-ghost *:w-12! *:h-12! space-x-1">
        {options.map((option) => {
          return (
            <Button
              icon={ICON[option.value] ?? ICON[option.sub?.toLowerCase() ?? ""]}
              onClick={() => setLocal(option.value)}
              className={option.value === local ? "btn-primary btn-active" : ""}
            />
          );
        })}
      </div>
    </div>
  );
}
