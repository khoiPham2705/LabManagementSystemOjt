import { useLocation, type To } from "react-router";

import useNav from "@hooks/use-nav";

import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import type { T_RoutePath } from "@layouts/app/main/side-panel";

export default function NavigationOptions({
  options: items,
  level = 0,
}: {
  options?: T_RoutePath[];
  level?: number;
}) {
  const navigate = useNav();
  const location = useLocation();

  const nav = (path: To) => () => navigate(path);

  function isCurrent(path: string, exact = false) {
    const s = location.pathname.startsWith(path);
    const e = location.pathname === path;

    return exact ? e : s;
  }

  if (!items) return <></>;

  return (
    <div className="content flex coll">
      {items.map(({ path, icon, name, exact, subroutes }) => {
        const clss = ["btn-primary btn-ghost btn-block text-md font-bold"];

        const cur = isCurrent(path, exact);
        if (cur) clss.push("btn-active");

        return (
          <>
            <Button
              className={clss.join(" ")}
              onClick={nav(path)}
              key={path}
              style={{
                marginLeft: level * 8,
                filter: `brightness(${1 - level * 0.08})`,
              }}
            >
              <div className="text">
                {level ? "└ " : ""}
                {name}
              </div>
              <Icon name={icon} size="1.75em" />
            </Button>

            <NavigationOptions options={subroutes} level={level + 1} />
          </>
        );
      })}
    </div>
  );
}
