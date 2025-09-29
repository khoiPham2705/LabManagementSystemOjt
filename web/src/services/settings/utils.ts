import { SettingsProvider, StringConfig } from ".";
import type { T_ConfigProps } from "./type";

export function createStringConfigs(
  props: Record<string, T_ConfigProps<string>>
): SettingsProvider {
  const settings = new SettingsProvider();

  for (const confName in props) {
    settings.set(confName, new StringConfig(props[confName]));
  }

  return settings;
}
