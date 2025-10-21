import { createContext, useContext, useState } from "react";
import type { T_AlertData, T_AlertBannerCtx, T_AlertBannerProps } from "./type";
import { randomString } from "@utils/string";

const AlertBannerContext = createContext<T_AlertBannerCtx | null>(null);

export function useAlertBanner() {
  const data = useContext(AlertBannerContext);

  if (!data) {
    throw new Error("useAlertBanner must be used within it's provided context");
  }

  return { show: data.show, clearAll: data.clearAll, close: data.close };
}

export function useAlertBannerList() {
  const data = useContext(AlertBannerContext);

  if (!data) {
    return [];
  }

  return data.alerts;
}

export function AlertBannerProvider(props: React.PropsWithChildren) {
  const [alerts, setAlerts] = useState<T_AlertData[]>([]);

  function removeWith(id: string) {
    setAlerts((_a) => {
      const arr = [..._a];
      return arr.filter((a) => a.id !== id);
    });
  }

  function show(props: T_AlertBannerProps) {
    const id = randomString(16);
    const newAlert = { id, data: props };

    setAlerts((_a) => [..._a, newAlert]);

    return {
      remove() {
        removeWith(id);
      },
    };
  }

  function clearAll() {
    setAlerts([]);
  }

  const value = {
    alerts,

    show,
    close: removeWith,
    clearAll,
  };

  return (
    <AlertBannerContext.Provider value={value}>
      {props.children}
    </AlertBannerContext.Provider>
  );
}
