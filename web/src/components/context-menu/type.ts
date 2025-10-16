export interface I_ToggleZoneProps {
  onContextMenu(e: React.UIEvent): void;
  onMouseDown(e: React.MouseEvent): void;

  "data-context-menu-state": "active" | "inactive";
  tabIndex: number;
}

export type T_OptionProps = {
  text?: string;
  icon?: string;

  onClick?: (e: React.MouseEvent) => void;
} | null;

type T_ContextMenuPos = [number, number];

export type T_UseContextProps = {
  options: T_OptionProps[];
  children?: (props: { ToggleZoneProps: I_ToggleZoneProps }) => React.ReactNode;
};

export interface I_ContextMenuContext {
  options?: T_OptionProps[];

  open(): void;
  close(): void;

  pos: T_ContextMenuPos;
  active: boolean;
  rendering: boolean;

  ref: React.RefObject<HTMLDivElement | null>;
}
