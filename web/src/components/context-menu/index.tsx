import { useEffect, useState } from "react";

import { Icon } from "@components/icons/google";
import { useContextMenuData } from "./context";

function stopProp(e: React.MouseEvent) {
  e.stopPropagation();
  e.preventDefault();
}

export function ContextMenu() {
  const {
    pos,
    active,
    rendering,
    ref,
    options = [],
    close: closeMenu,
  } = useContextMenuData();

  const [curIndex, setCurIndex] = useState(0);

  useEffect(() => {
    document.addEventListener("keydown", handleKeyDown);

    return () => {
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, []);

  useEffect(() => {
    if (!rendering) return;

    setCurIndex(-1);
  }, [rendering]);

  if (!rendering) {
    return <></>;
  }

  const { width = 0, height = 0 } = ref.current?.getBoundingClientRect() ?? {};
  const [posX, posY] = pos;

  const left = posX + width > innerWidth - 1_6 ? posX - width : posX;
  const top = posY + height > innerHeight - 1_6 ? posY - height : posY;

  function runClickOfNthElement(nth: number) {
    const target = ref.current?.children.item(nth);

    if (target instanceof HTMLElement) {
      target.click();
    }
  }

  function handleKeyDown(e: KeyboardEvent) {
    const { key } = e;

    const MAX_I = options.length - 1;

    switch (key) {
      case "ArrowUp": {
        setCurIndex((a) => (a - 1 < 0 ? MAX_I : a - 1));
        break;
      }

      case "ArrowDown": {
        setCurIndex((a) => (a + 1 > MAX_I ? 0 : a + 1));
        break;
      }

      case "Escape": {
        closeMenu();
        break;
      }

      case "Enter": {
        runClickOfNthElement(curIndex);
        break;
      }
    }
  }

  return (
    <div
      className="context-menu"
      tabIndex={0}
      ref={ref}
      style={{
        left,
        top,

        opacity: active ? 1 : 0,
        transition: "opacity 0.2s",
      }}
      /** */
      onMouseDown={stopProp}
      onContextMenu={stopProp}
    >
      {options.length ? (
        options.map((option, index) => {
          if (!option) {
            return <hr className="border-base-content/20 my-0.5" />;
          }

          const { icon, text } = option;
          const CLSS = ["btn btn-sm btn-secondary btn-ghost h-9 pl-4 pr-16"];

          if (index === curIndex) {
            CLSS.push("btn-active");
          }

          if (!active) {
            CLSS.push("pointer-events-none");
          }

          return (
            <button
              className={CLSS.join(" ")}
              tabIndex={-1}
              onClick={() => {
                // console.log(text);
                closeMenu();
              }}
            >
              <Icon name={icon ?? ""} size="1.5em" />
              <div className="flex-1">{text}</div>
            </button>
          );
        })
      ) : (
        <NoActionAvailable />
      )}
    </div>
  );
}

function NoActionAvailable() {
  return (
    <div className="italic text-base-content/70 tactr py-4">No actions are available</div>
  );
}
