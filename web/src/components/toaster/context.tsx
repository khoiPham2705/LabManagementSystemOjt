import { createContext, useContext, useRef, useState } from "react";
import Toaster from "./component";

type T_Content = React.ReactNode;

export type T_ToasterProps = {
  icon: string;
  color: string;
  content: T_Content;
};

type T_OpenProps = Partial<T_ToasterProps>;

export type T_ToasterContext = {
  close(): void;
  open(props: T_OpenProps & { duration?: number }): void;

  error(content?: T_Content, duration?: number): void;
  note(content?: T_Content, duration?: number): void;
  success(content?: T_Content, duration?: number): void;
  warn(content?: T_Content, duration?: number): void;
};

export const ToasterContext = createContext<T_ToasterContext | null>(null);

type Timeout = any;

export function ToasterProvider(props: React.PropsWithChildren) {
  const timeoutRef = useRef<Timeout>(0);

  const [content, setContent] = useState<T_Content>("This is a toaster");
  const [icon, setIcon] = useState<string>("info");
  const [color, setColor] = useState<string>("neutral");
  const [active, setActive] = useState(false);

  function cap(c = 2000) {
    return Math.max(500, c);
  }

  function open(props: T_OpenProps & { duration?: number }) {
    const { color, duration, icon, content } = props;

    setContent(content ?? "");
    setIcon(icon ?? "info");
    setColor(color ?? "neutral");
    setActive(true);

    clearTimeout(timeoutRef.current);
    timeoutRef.current = setTimeout(close, cap(duration));
  }

  function error(content = "An error occured", duration = 2000) {
    open({ content, color: "error", icon: "error", duration });
  }

  function success(content: string, duration = 2000) {
    open({ content, color: "success", icon: "check_circle", duration });
  }

  function note(content: string, duration = 2000) {
    open({ content, color: "neutral", icon: "note", duration });
  }

  function warn(content: string, duration = 2000) {
    open({ content, color: "warning", icon: "note", duration });
  }

  function close() {
    clearTimeout(timeoutRef.current);
    setActive(false);
  }

  const value = {
    open,
    close,
    error,
    success,
    warn,
    note,
  };

  const data = { content, color, icon, active, setActive };

  return (
    <ToasterContext.Provider value={value}>
      {props.children}
      <Toaster {...data} active={active} />
    </ToasterContext.Provider>
  );
}

export function useToaster() {
  const data = useContext(ToasterContext);
  if (!data) {
    throw new Error("Toaster context not found");
  }

  return data;
}
