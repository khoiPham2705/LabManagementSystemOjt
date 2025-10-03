import { createContext, useContext, useEffect, useState } from "react";

import type { I_DataProvider } from "./index";
import type { T_AuthState } from "./iam/type";

type T_ProviderContext = {
  provider: I_DataProvider;
};

const AppDataContext = createContext<T_ProviderContext | null>(null);

export function useAppContext(): T_ProviderContext {
  const data = useContext(AppDataContext);

  if (!data) {
    throw new Error("useAppData must be used within it's provided context");
  }

  return data;
}

export function useAppData(): I_DataProvider {
  const data = useAppContext();
  return data.provider;
}

export function AppDataProvider(props: React.PropsWithChildren<T_ProviderContext>) {
  const { provider } = props;

  //? State set up as a way to trigger a re-render when transitioning between states
  const [_, setAuthState] = useState<T_AuthState>("INITIAL");

  function handleAuthState(state: T_AuthState) {
    setAuthState(state);
  }

  useEffect(() => {
    const controller = new AbortController();
    const sub = provider.auth.onAuthStateChange(handleAuthState);

    //? Request should have a signal attached to it
    // TODO: Attach a signal to the request
    provider.auth.getUser();

    return () => {
      controller.abort();
      sub.unsubscribe();
    };
  }, [provider]);

  return (
    <AppDataContext.Provider value={{ provider: props.provider }}>
      {props.children}
    </AppDataContext.Provider>
  );
}
