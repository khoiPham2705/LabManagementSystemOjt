import { createContext, useContext, useEffect, useRef, useState } from "react";

import type { I_ContextMenuContext, T_UseContextProps } from "./type";
import { ContextMenu } from ".";

const ContextMenuContext = createContext<I_ContextMenuContext | null>(null);

export function useContextMenuData() {
  const data = useContext(ContextMenuContext);

  if (!data) {
    throw new Error("useContextMenuData() must be used within it's provided context!");
  }

  return data;
}

export function ContextMenuProvider(props?: T_UseContextProps) {
  const timeoutRef = useRef(0);
  const menuRef = useRef<HTMLDivElement | null>(null);

  const { options = [] } = props ?? {};

  const [pos, setPos] = useState<[number, number]>([-1, -1]);
  const [active, setActive] = useState(false);
  const [rendering, setRendering] = useState(false);

  function toggleActive() {
    setRendering(true);

    //? Delaying 1ms for position re-calibrate
    setTimeout(setActive, 1, true);
  }

  function toggleInactive(delayMs: number) {
    setActive(false);

    clearTimeout(timeoutRef.current);
    timeoutRef.current = setTimeout(() => setRendering(false), delayMs);
  }

  function open() {
    toggleActive();
  }

  function close() {
    toggleInactive(200);
  }

  function onContextMenu(e: React.PointerEvent) {
    const { clientX, clientY } = e;
    e.preventDefault();
    e.stopPropagation();

    setPos([clientX, clientY]);
    toggleActive();
  }

  function onMouseDown(e: React.MouseEvent) {
    if (!active || e.button !== 2) {
      return;
    }

    e.stopPropagation();
  }

  function handleBlur() {
    close();
  }

  useEffect(() => {
    if (!rendering) {
      return;
    }

    document.addEventListener("mousedown", handleBlur);
    window.addEventListener("blur", handleBlur);

    return () => {
      document.removeEventListener("mousedown", handleBlur);
      window.removeEventListener("blur", handleBlur);
    };
  }, [rendering]);

  const contextMenuState: "active" | "inactive" = rendering ? "active" : "inactive";

  const ToggleZoneProps = {
    onContextMenu,
    onMouseDown,
    tabIndex: 0,
    "data-context-menu-state": contextMenuState,
  };

  const value = {
    pos,
    ref: menuRef,

    open,
    close,

    active,
    rendering,

    options,
  };

  return (
    <ContextMenuContext.Provider value={value}>
      {props?.children ? props.children({ ToggleZoneProps }) : <></>}
      <ContextMenu />
    </ContextMenuContext.Provider>
  );
}
