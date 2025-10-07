export interface I_SlidePanel {
  open(): void;
  close(renderOffDelay?: number): void;
  toggleFullscreen(): void;

  toggle(): void;

  fullscreen: boolean;
  active: boolean;
  rendering?: boolean;
}

export type T_SlidePanelProps = React.PropsWithChildren<{
  controller: I_SlidePanel;
  defaultWidth?: string;
}>;
