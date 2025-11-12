export type T_HeaderData = {
  icon: string;
  title: string;
  description: string;
  tabs: string[];
};

export interface I_HeaderMethod {
  setInfo(props: Partial<T_HeaderData>, partial?: boolean): void;
  resetHeader(): void;

  currentTab: string;
  setCurrentTab: (s: string) => void;
}

export interface I_TabsData {
  current: string;
  setCurrent: (s: string) => void;
}

export type T_HeaderCtx = { info: T_HeaderData } & I_HeaderMethod;
