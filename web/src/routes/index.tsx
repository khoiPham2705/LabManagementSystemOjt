import { Route, Routes } from "react-router";

import BuidlingInProgressPanel from "@layouts/single/in-progress";
import { useAppData } from "@services/data/context";
import { RouteDefinition } from "./definition";
import { checkPrivileges } from "@utils/privilege";
import NotAuthorized from "@layouts/single/not-authorized";

export default function ApplicationRoutes() {
  const { auth } = useAppData();
  const user = auth.user;

  if (!user) {
    return <></>;
  }

  const privileges = user.privilegeCodes;

  const routes = Object.values(RouteDefinition);

  return (
    <Routes>
      {routes.map((route) => {
        if (!checkPrivileges(privileges, route.privileges)) {
          return <Route path={route.path} element={<NotAuthorized />} />;
        }

        return <Route path={route.path} element={route.element} />;
      })}

      <Route element={<BuidlingInProgressPanel />} path="*" />
    </Routes>
  );
}
