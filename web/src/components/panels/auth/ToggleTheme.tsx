import { useEffect, useState } from "react";

import { Button } from "@components/shared/buttons";
import { useSettings } from "@services/settings/context";

const ICON: Record<string, string> = {
  "lab-dark": "dark_mode",
  "lab-light": "light_mode",
  "modern-light": "drone_2",
  "cyber-dark": "code",
  "nature-light": "temp_preferences_eco",
};

export default function ToggleTheme() {
  const settings = useSettings();
  const config = settings.get("app_theme")!;

  const [local, setLocal] = useState(config.getValue());
  useEffect(() => config.setValue(local), [local]);

  return (
    <div className="text-center">
      <div className="my-2 text-sm text-base-content/50">Color theme</div>

      <div className="*:btn-ghost *:w-12! *:h-12!">
        {config.getOptions().map((option) => (
          <Button
            icon={ICON[option.value]}
            onClick={() => setLocal(option.value)}
            className={option.value === local ? "btn-primary btn-active" : ""}
          />
        ))}
      </div>
    </div>
  );
}
