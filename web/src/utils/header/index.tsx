import { createContext, useCallback, useContext, useEffect, useState } from "react";

import type { T_HeaderData, T_HeaderCtx } from "./type";

const AppHeaderContext = createContext<T_HeaderCtx | null>(null);

export function useHeader() {
  const data = useContext(AppHeaderContext);

  if (!data) {
    throw new Error("useHeader must be used within it's provided context");
  }

  return data;
}

export function AppHeader(props: Partial<T_HeaderData>) {
  const header = useHeader();

  const dep = Object.values(props).join(" - ");

  useEffect(() => {
    header.setInfo(props);

    // console.log(dep);

    return () => {
      // header.resetHeader();
    };
  }, [dep]);

  return <></>;
}

export function AppHeaderProvider(
  props: React.PropsWithChildren<{ info?: Partial<T_HeaderData> }>
) {
  const defaultHeader = {
    title: props?.info?.title ?? "",
    description: props?.info?.description ?? "",
    icon: props?.info?.icon ?? "",
    tabs: props?.info?.tabs ?? [],
  };

  const [headerInfo, setHeaderInfo] = useState<T_HeaderData>(defaultHeader);

  const setInfo = useCallback((props: Partial<T_HeaderData>) => {
    setHeaderInfo((o) => {
      const old = { ...o };
      const list = Object.keys(old) as (keyof T_HeaderData)[];

      for (const field of list) {
        // TODO: Type issue, please seek guidance from the Type God!
        (old[field] as any) = props[field] ?? defaultHeader[field];
      }

      return old;
    });
  }, []);

  useEffect(() => {
    // console.log(headerInfo);
  }, [headerInfo]);

  const { title } = headerInfo;

  useEffect(() => {
    document.title = title;
  }, [title]);

  function resetHeader() {
    setHeaderInfo(defaultHeader);
  }

  return (
    <AppHeaderContext.Provider value={{ info: headerInfo, setInfo, resetHeader }}>
      {props.children}
    </AppHeaderContext.Provider>
  );
}
