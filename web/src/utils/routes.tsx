import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { useLocation, useParams } from "react-router";

import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import { copyToClipboard } from "@utils/clipboards";

type T_Comp = React.ReactNode;

type T_ElementProps = {
  error?: T_Comp;
  loading?: T_Comp;
  element: T_Comp;

  loader: (params: T_CompLoader) => Promise<any>;
};

type T_CompLoader = {
  params: ReturnType<typeof useParams>;
  location: ReturnType<typeof useLocation>;
  signal: AbortSignal;
};

type T_Data<T, E = any> = {
  state: "loading" | "error" | "done";
  data: T | null;
  error: E | null;
};

type T_Context = { data: T_Data<any> | null; reload(): Date; timestamp: Date };

const CustomRouteContext = createContext<T_Context | null>(null);

export function useRouteData<T>() {
  const ctx = useContext(CustomRouteContext);

  if (!ctx) {
    throw new Error("useRouteData must be used within it's provided context!");
  }

  return { ...ctx, data: ctx.data?.data as T };
}

export function useRouteError() {
  const ctx = useContext(CustomRouteContext);

  if (!ctx) {
    throw new Error("useRouteData must be used within it's provided context!");
  }

  const error =
    ctx.data?.error ??
    new Error("useRouteError must be used within it's provided context");

  return { ...ctx, error };
}

function DefaultLoadingPanel() {
  return (
    <div className="w-full h-full flex aictr jcctr coll gap-16">
      <div className="loading loading-spinner loading-xl scale-150"></div>
      Hang on tight! Fetching your data!
    </div>
  );
}

function DefaultErrorPanel() {
  const { error, reload, timestamp } = useRouteError();

  let message = "An unknown error has occured!";

  if ("message" in error) {
    message = "Message: " + error.message;
  }

  function copyStack() {
    let stack = message;

    if ("stack" in error) {
      stack = error.stack;
    }

    copyToClipboard(stack).catch(() => alert("Cannot copy to clipboard!"));
  }

  return (
    <div className="w-full h-full flex aictr jcctr coll gap-16">
      <div className="flex coll gap-8">
        <Icon name="error" size="5rem" />
        <div className="flex aictr coll gap-2">
          <div className="text-xl">An error has occured</div>
          <div>We are sorry for the inconvenience! Please try again later!</div>
        </div>
      </div>

      <div className="flex aictr coll gap-4 w-full">
        <div className="text-md bg-base-300 py-4 px-8 rounded-field max-w-7/10 overflow-hidden">
          <pre className="w-full whitespace-nowrap text-ellipsis overflow-hidden">
            {message}
          </pre>
        </div>
        <div className="text-base-content/50">
          Timestamp: {timestamp.toLocaleString()}
        </div>
      </div>

      <div className="*:px-5 *:py-3 flex gap-4">
        <Button className="btn-primary" onClick={reload}>
          <Icon name="refresh" />
          Reload Page
        </Button>

        <Button className="btn-soft border-2 border-base-300" onClick={copyStack}>
          <Icon name="terminal" />
          Copy stack trace
        </Button>
      </div>
    </div>
  );
}

export function CustomRouteElement(props: T_ElementProps) {
  const {
    loader,
    loading: LoadingElement,
    element: MainElement,
    error: ErrorElement,
  } = props;

  const location = useLocation();
  const params = useParams();
  const pathname = location.pathname;

  const [data, setData] = useState<T_Data<any> | null>(null);
  const [timestamp, setTimestamp] = useState(new Date());

  useEffect(() => {
    const controller = new AbortController();

    async function load() {
      try {
        const data = await loader({ params, location, signal: controller.signal });
        setData({ state: "done", error: null, data });
      } catch (error) {
        setData({ state: "error", data: null, error });
      }
    }

    setData({ state: "loading", error: null, data: null });
    load();

    return () => {
      setData(null);
      controller.abort();
    };
  }, [loader, pathname, timestamp]);

  const reload = useCallback(() => {
    const newDate = new Date();
    setTimestamp(newDate);
    return newDate;
  }, []);

  return (
    <CustomRouteContext.Provider value={{ data, reload, timestamp }}>
      {(() => {
        if (data === null) {
          return "";
        }

        if (data.state === "loading") {
          return LoadingElement ?? <DefaultLoadingPanel />;
        }

        if (data.state === "error") {
          return ErrorElement ?? <DefaultErrorPanel />;
        }

        return MainElement;
      })()}
    </CustomRouteContext.Provider>
  );
}
