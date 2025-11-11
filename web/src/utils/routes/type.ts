import type { useLocation, useParams } from "react-router";

export type T_Comp = React.ReactNode;

export type T_Loader = (params: T_CompLoader) => Promise<any>;

export type T_ElementProps = {
  error?: T_Comp;
  loading?: T_Comp;
  element: T_Comp;

  loader?: T_Loader;
  render?: boolean;
};

export type T_CompLoader = {
  params: ReturnType<typeof useParams>;
  location: ReturnType<typeof useLocation>;
  signal: AbortSignal;
};

export type T_Data<T, E = any> = {
  state: "reloading" | "loading" | "error" | "done";
  data: T | null;
  error: E | null;
};

export type T_Context = {
  data: T_Data<any> | null;
  loadData(reloading?: boolean): string; // ISO Timestamp (-RELOAD);
  timestamp: string; // ISO Timestamp (-RELOAD);
};
