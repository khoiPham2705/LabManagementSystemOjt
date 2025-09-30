import { useCallback } from "react";
import { useLocation, useNavigate, type NavigateOptions, type To } from "react-router";

type T_PathProps = {
  origin?: string;
  pathname?: string;
  search?: string;
  hash?: string;
};

interface I_NavSignature {
  (navTo: To, options?: NavigateOptions): void;
  (delta: number): void;
}

// TODO: Write unit test for this function
function getPath(locObj: T_PathProps) {
  const { origin = location.origin, pathname = "", search = "", hash = "" } = locObj;
  return `${origin}${pathname}${search}${hash}`;
}

function getUrl(partialPath: string, baseURL?: string) {
  return new URL(partialPath, baseURL ?? location.origin);
}

export default function useNav() {
  const navigate = useNavigate();
  const location = useLocation();

  //? useCallback only matters if it is declared inline!
  const nav = useCallback<I_NavSignature>(
    (navTo: To | number, options: NavigateOptions = {}) => {
      if (typeof navTo === "number") {
        navigate(navTo);
        return;
      }

      const curPath = getPath(location);

      let toPath = "";

      if (typeof navTo === "string") {
        toPath = navTo;
      } else {
        toPath = getPath(navTo);
      }

      const curURL = getUrl(curPath);
      const nextURL = getUrl(toPath);

      if (curURL.href === nextURL.href) {
        return;
      }

      navigate(navTo, options);
    },
    [location, navigate]
  );

  return nav;
}
