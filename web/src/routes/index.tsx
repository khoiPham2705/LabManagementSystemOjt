import { Route, Routes } from "react-router";

import AccountsRouteItem from "./accounts";
import BuidlingInProgressPanel from "@layouts/single/InProgress";
import SettingsRouteItem from "./settings";

export default function ApplicationRoutes() {
  return (
    <Routes>
      <Route element={<AccountsRouteItem />} path="/accounts" />
      <Route element={<SettingsRouteItem />} path="/settings" />
      <Route element={<BuidlingInProgressPanel />} path="*" />
    </Routes>
  );
}
