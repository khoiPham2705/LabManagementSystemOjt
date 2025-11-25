import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";

import { useLocation, useParams } from "react-router";

import LoadingPanel from "@layouts/single/loading-panel";
import RouteErrorPanel from "@layouts/single/route-error-panel";

import type { T_Context, T_Data, T_ElementProps, T_Loader } from "./type";
import { AxiosError } from "axios";

const RELOAD_PREFIX = "-RELOAD";

function normalizeTime(time: string) {
  if (time.endsWith(RELOAD_PREFIX)) {
    return time.split(RELOAD_PREFIX)[0];
  }

  return time;
}

const stamp = (reloading?: boolean) =>
  new Date().toISOString() + (reloading ? RELOAD_PREFIX : "");

const getState = (dateStr: string) =>
  dateStr.endsWith(RELOAD_PREFIX) ? "reloading" : "loading";

const CustomRouteContext = createContext<T_Context | null>(null);

export function useRouteData<T>() {
  const ctx = useContext(CustomRouteContext);

  if (!ctx) {
    throw new Error("useRouteData must be used within it's provided context!");
  }

  return { ...ctx, data: ctx.data?.data as T, state: ctx.data?.state };
}

export function useRouteError() {
  const ctx = useContext(CustomRouteContext);

  if (!ctx) {
    throw new Error("useRouteData must be used within it's provided context!");
  }

  const error =
    ctx.data?.error ??
    new Error("useRouteError must be used within it's provided context");

  return useMemo(() => ({ ...ctx, error }), [ctx]);
}

export function CustomRouteElement(props: T_ElementProps) {
  const {
    loader,
    loading: LoadingElement,
    element: MainElement,
    error: ErrorElement,
    render = true,
  } = props;

  const location = useLocation();
  const params = useParams();
  const pathname = location.pathname;

  const [data, setData] = useState<T_Data<any> | null>(null);
  const [timestamp, setTimestamp] = useState(stamp());

  async function load(loader: T_Loader, controller: AbortController) {
    try {
      const data = await loader({ params, location, signal: controller.signal });
      setData({ state: "done", error: null, data });
    } catch (error) {
      setData({ state: "error", data: null, error });
    }
  }

  useEffect(() => {
    if (!loader) {
      setData({ state: "done", data: { message: "No loader function" }, error: null });
      return;
    }

    const controller = new AbortController();
    const state = getState(timestamp);

    setData((d) => ({
      data: state === "loading" ? null : d?.data ?? null,
      state,
      error: null,
    }));

    load(loader, controller);

    return () => {
      controller.abort();
    };
  }, [loader, pathname, timestamp]);

  const reload = useCallback((reloading?: boolean) => {
    const newDate = stamp(reloading);
    setTimestamp(newDate);
    return newDate;
  }, []);

  return (
    <CustomRouteContext.Provider
      value={{ data, loadData: reload, timestamp: normalizeTime(timestamp) }}
    >
      {(() => {
        if (!render) {
          return;
        }

        if (data === null) {
          return "";
        }

        if (data.state === "loading") {
          return LoadingElement ?? <LoadingPanel />;
        }

        if (data.state === "error") {
          return ErrorElement ?? <RouteErrorPanel />;
        }

        return MainElement;
      })()}
    </CustomRouteContext.Provider>
  );
}
