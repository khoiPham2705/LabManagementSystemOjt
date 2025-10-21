import { Icon } from "@components/icons/google";

import { useAlertBanner, useAlertBannerList } from "./context";
import type { T_AlertData } from "./type";

export function AlertBannersDisplay() {
  const alertLists = useAlertBannerList();

  return (
    <div>
      {alertLists.map((props) => (
        <AlertBanner {...props} key={props.id} />
      ))}
    </div>
  );
}

function AlertBanner(props: T_AlertData) {
  const {
    message = "Failed to reach the server (Server is down!)",
    icon = "info",
    type = "info",
    permanent,
  } = props.data;

  const alert = useAlertBanner();

  const CLSS = ["h-8 flex aictr jcctr gap-4 m-1 rounded-field z-99"];

  //? Tailwind's color
  switch (type) {
    case "warning": {
      CLSS.push("bg-warning text-warning-content");
      break;
    }

    case "error": {
      CLSS.push("bg-error text-error-content");
      break;
    }

    case "success": {
      CLSS.push("bg-success text-success-content");
      break;
    }

    case "primary": {
      CLSS.push("bg-primary text-primary-content");
      break;
    }

    case "secondary": {
      CLSS.push("bg-secondary text-secondary-content");
      break;
    }

    case "accent": {
      CLSS.push("bg-accent text-accent-content");
      break;
    }

    case "info":
    default: {
      CLSS.push("bg-info text-info-content");
      break;
    }
  }

  function close() {
    alert.close(props.id);
  }

  return (
    <div className={CLSS.join(" ")}>
      <Icon name={icon} />
      <div className="font-semibold">{message}</div>
      {permanent || (
        <span className="link link-hover" onClick={close}>
          Dismiss
        </span>
      )}
    </div>
  );
}
