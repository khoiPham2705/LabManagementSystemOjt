import { useLocation, useNavigate } from "react-router";

import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

type T_NavItem = {
  icon: string;
  name: string;
  path: string;

  exact?: boolean;
};

export default function NavigationOptions({ options: items }: { options: T_NavItem[] }) {
  const navigate = useNavigate();
  const location = useLocation();

  const nav = (path: string) => () => navigate(path);

  function isCurrent(path: string, exact = false) {
    const s = location.pathname.startsWith(path);
    const e = location.pathname === path;

    return exact ? e : s;
  }

  return (
    <div className="content flex coll *:flex-1 *:gap-4 *:py-2.5 gap-1">
      {items.map(({ path, icon, name, exact }) => {
        const cur = isCurrent(path, exact);
        const func = cur ? undefined : nav(path);
        const clss = ["btn-primary btn-ghost"];
        if (cur) clss.push("btn-active");

        return (
          <Button className={clss.join(" ")} onClick={func}>
            <Icon name={icon} />
            <div className="side-text">{name}</div>
          </Button>
        );
      })}
    </div>
  );
}
