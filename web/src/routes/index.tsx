import { Route, Routes } from "react-router";

import BuidlingInProgressPanel from "@layouts/single/in-progress";

import AccountsRouteItem from "./accounts";
import MonitorRouteItem from "./monitor";

export default function ApplicationRoutes() {
  return (
    <Routes>
      <Route element={<AccountsRouteItem />} path="/accounts/*" />
      <Route element={<MonitorRouteItem />} path="/monitor/*" />

      <Route element={<BuidlingInProgressPanel />} path="*" />
    </Routes>
  );
}
