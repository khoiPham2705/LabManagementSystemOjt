export type T_HeaderData = {
  icon: string;
  title: string;
  description: string;
  tabs: string[];
};

export interface I_HeaderMethod {
  setInfo(props: Partial<T_HeaderData>): void;
  resetHeader(): void;
}

export type T_HeaderCtx = { info: T_HeaderData } & I_HeaderMethod;
