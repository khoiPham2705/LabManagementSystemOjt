import { useLocation, useNavigate, type To } from "react-router";

import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import useNav from "@hooks/useNav";

type T_NavItem = {
  icon: string;
  name: string;
  path: string;

  exact?: boolean;
};

export default function NavigationOptions({ options: items }: { options: T_NavItem[] }) {
  const navigate = useNav();
  const location = useLocation();

  const nav = (path: To) => () => navigate(path);

  function isCurrent(path: string, exact = false) {
    const s = location.pathname.startsWith(path);
    const e = location.pathname === path;

    return exact ? e : s;
  }

  return (
    <div className="content flex coll *:flex-1 *:gap-4 *:py-2.5 gap-1">
      {items.map(({ path, icon, name, exact }) => {
        const clss = ["btn-primary btn-ghost text-md font-medium"];

        const cur = isCurrent(path, exact);
        if (cur) clss.push("btn-active");

        return (
          <Button className={clss.join(" ")} onClick={nav(path)} key={path}>
            <div className="text">{name}</div>
            <Icon name={icon} />
          </Button>
        );
      })}
    </div>
  );
}
