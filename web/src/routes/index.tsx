import { Route, Routes } from "react-router";

import AccountsRouteItem from "./accounts";
import BuidlingInProgressPanel from "@layouts/single/InProgress";

export default function ApplicationRoutes() {
  return (
    <Routes>
      <Route element={<AccountsRouteItem />} path="/accounts" />
      <Route element={<BuidlingInProgressPanel />} path="*" />
    </Routes>
  );
}
