import { useEffect, useState } from "react";

import { Icon } from "@components/icons/google";

import type { T_ToasterProps } from "./context";

function translateColor(color?: string) {
  switch (color) {
    case "primary":
      return "alert-primary";
    case "secondary":
      return "alert-secondary";
    case "accent":
      return "alert-accent";
    case "info":
      return "alert-info";
    case "success":
      return "alert-success";
    case "warning":
      return "alert-warning";
    case "error":
      return "alert-error";

    default:
    case "neutral":
      return "alert-neutral";
  }
}

type T_Props = T_ToasterProps & { active?: boolean; setActive(b: boolean): void };

export default function Toaster(props: T_Props) {
  const [render, setRender] = useState(false);
  const { content, color, icon, active, setActive } = props;

  const cColor = translateColor(color);
  const className = ["alert", cColor].join(" ");

  function toggle(a = false) {
    return () => setRender(a);
  }

  useEffect(() => {
    if (active) {
      toggle(true)();
      return;
    }

    const to = setTimeout(toggle(false), 2000);

    return () => {
      clearTimeout(to);
    };
  }, [active]);

  if (!render) {
    return;
  }

  const cs = content.split("<sub/>");

  function handleClick() {
    setActive(false);
  }

  return (
    <div
      className="toast toast-center h-32 transition-all z-100"
      style={{ opacity: active ? 1 : 0 }}
      onClick={handleClick}
    >
      <div className={className}>
        <Icon name={icon} size={"1.6rem"} />
        <div className="flex coll font-semibold pr-2">
          <span className="mb-0.5">{cs[0]}</span>
          <span className="text-sm font-mono">{cs[1]}</span>
        </div>
      </div>
    </div>
  );
}
