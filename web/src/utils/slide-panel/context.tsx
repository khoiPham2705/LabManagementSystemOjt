import { createContext, useContext, useRef, useState } from "react";

import { Button } from "@components/shared/buttons";

import type { I_SlidePanel, T_SlidePanelProps } from "./type";
import { Icon } from "@components/icons/google";

type T_SlideContext = I_SlidePanel;

const CLSS = {
  wrapper: "fixed! top-0 left-0 w-full h-full flex jcend z-5",
  panel: "h-full bg-base-100 flex rounded-l-box overflow-hidden",
};

const SlidePanelContext = createContext<T_SlideContext | null>(null);

export function useSlideProps(openDef = false): I_SlidePanel {
  const timeout = useRef<number | null>(null);

  const [fullscreen, setFullscreen] = useState(false);
  const [active, setIsActive] = useState(openDef);
  const [rendering, setIsRender] = useState(openDef);

  function open() {
    setIsActive(true);
    setIsRender(true);
  }

  function close(renderOffDelay = 300) {
    if (timeout.current) {
      clearTimeout(timeout.current);
    }

    setIsActive(false);

    timeout.current = setTimeout(() => {
      setIsRender(false);
      setFullscreen(false);
    }, renderOffDelay);
  }

  function toggle() {
    if (active) {
      close();
    } else {
      open();
    }
  }

  const toggleFullscreen = () => setFullscreen((c) => !c);

  const value = {
    open,
    close,
    toggleFullscreen,

    toggle,

    fullscreen,
    active,
    rendering,
  };

  return value;
}

export function useSlidePanel() {
  const data = useContext(SlidePanelContext);

  if (!data) {
    throw new Error("useSlidePanel must be used within it's provided context");
  }

  return data;
}

export function SlidePanelWrapper(props: T_SlidePanelProps) {
  // return function Wrapper(props: React.PropsWithChildren) {
  return (
    <SlidePanelContext.Provider value={props.controller}>
      <ChildrenWrapper defaultWidth={props.defaultWidth}>
        {props.children}
      </ChildrenWrapper>
    </SlidePanelContext.Provider>
  );
  // };
}

function ChildrenWrapper(props: React.PropsWithChildren<{ defaultWidth?: string }>) {
  const {
    active,
    rendering,
    fullscreen: full,
    toggleFullscreen,
    close,
  } = useSlidePanel();

  const closePanel = () => close(310);

  return (
    <div
      className={CLSS.wrapper}
      style={{
        backgroundColor: `rgba(0,0,0,${active ? 0.5 : 0})`,
        transition: "background-color 0.3s",
        pointerEvents: rendering ? "auto" : "none",
      }}
      // onClick={closePanel}
    >
      <div
        className={CLSS.panel}
        style={{
          width: full ? "calc(100% - 64px)" : props.defaultWidth ?? "60%",
          transform: active ? "" : "translateX(100%)",
          opacity: active ? 1 : 0,
          transition: "transform 0.3s ease, opacity 0.1s 0.1s",
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {!rendering || (
          <>
            <div className="flex coll p-5 gap-4 *:w-14 *:h-14 *:btn-soft bg-base-300">
              <Button icon="close" className="btn-error" onClick={closePanel} />
              <Button className="btn-primary" onClick={toggleFullscreen}>
                {
                  <Icon
                    name="arrow_back_ios_new"
                    style={{
                      transform: `rotate(${full ? -180 : 0}deg)`,
                      transition: "transform 0.4s",
                    }}
                  />
                }
              </Button>
            </div>

            {props.children}
          </>
        )}
      </div>
    </div>
  );
}
