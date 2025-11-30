import { createContext, useCallback, useContext, useEffect, useState } from "react";

import type { T_HeaderData, T_HeaderCtx, I_TabsData } from "./type";

const AppHeaderContext = createContext<T_HeaderCtx | null>(null);

export function useHeader() {
  const data = useContext(AppHeaderContext);

  if (!data) {
    throw new Error("useHeader must be used within it's provided context");
  }

  return data;
}

export function useTabHeader(): I_TabsData {
  const data = useContext(AppHeaderContext);

  if (!data) {
    throw new Error("useAppTab must be used within it's provided context");
  }

  return { current: data.currentTab, setCurrent: data.setCurrentTab };
}

export function AppHeader(props: Partial<T_HeaderData> & { partial?: boolean }) {
  const header = useHeader();

  const dep = Object.values(props).join(" - ");
  const par = props.partial;

  useEffect(() => {
    header.setInfo(props, par);

    // console.log(dep);

    return () => {
      // header.resetHeader();
    };
  }, [dep, par]);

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

  const [currentTab, setCurrentTab] = useState("");
  const [headerInfo, setHeaderInfo] = useState<T_HeaderData>(defaultHeader);

  const setInfo = useCallback((props: Partial<T_HeaderData>, partial?: boolean) => {
    setHeaderInfo((o) => {
      const old: any = { ...o };
      const list = Object.keys(old) as (keyof T_HeaderData)[];

      for (const field of list) {
        // TODO: Type issue, please seek guidance from the Type God!
        let newProp = props[field];

        if (newProp !== undefined) {
          old[field] = newProp;
          continue;
        }

        if (partial) {
          continue;
        }

        old[field] = defaultHeader[field];
      }

      return old;
    });
  }, []);

  useEffect(() => {
    // console.log(headerInfo);
  }, [headerInfo]);

  const { title, tabs } = headerInfo;

  useEffect(() => {
    document.title = title;
  }, [title]);

  useEffect(() => {
    if (!tabs.length) {
      setCurrentTab("");
      return;
    }

    const t = tabs[0];
    setCurrentTab(t);
  }, [tabs]);

  function resetHeader() {
    setHeaderInfo(defaultHeader);
  }

  return (
    <AppHeaderContext.Provider
      value={{ info: headerInfo, setInfo, resetHeader, setCurrentTab, currentTab }}
    >
      {props.children}
    </AppHeaderContext.Provider>
  );
}
