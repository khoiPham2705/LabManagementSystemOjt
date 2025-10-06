import { createContext, useContext, useEffect, useState } from "react";
import type { I_SettingsProvider } from "./type";

type T_AppSettingContext = I_SettingsProvider<string, string>;

export const AppSettingsContext = createContext<T_AppSettingContext | null>(null);

export function useSettings() {
  const data = useContext(AppSettingsContext);

  if (!data) {
    throw new Error("useSettings must be used within it's given context");
  }

  return data;
}

export function AppSettingsProvider(
  props: React.PropsWithChildren<{ settings: T_AppSettingContext }>
) {
  return (
    <AppSettingsContext.Provider value={props.settings}>
      {props.children}
    </AppSettingsContext.Provider>
  );
}
