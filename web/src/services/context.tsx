import { createContext, useContext, type PropsWithChildren } from "react";

import type { I_DataProvider } from ".";

const AppDataContext = createContext<I_DataProvider | null>(null);

export function useAppData() {
  const data = useContext(AppDataContext);

  if (!data) {
    throw new Error("useAppData must be used within it's provided context");
  }

  return data;
}

export function AppDataProvider(props: PropsWithChildren<{ provider: I_DataProvider }>) {
  return (
    <AppDataContext.Provider value={props.provider}>
      {props.children}
    </AppDataContext.Provider>
  );
}
