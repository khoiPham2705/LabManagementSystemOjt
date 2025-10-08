import { Route, Routes } from "react-router";

import BuidlingInProgressPanel from "@layouts/single/in-progress";

import AccountsRouteItem from "./accounts";

export default function ApplicationRoutes() {
  return (
    <Routes>
      <Route element={<AccountsRouteItem />} path="/accounts" />
      <Route element={<BuidlingInProgressPanel />} path="*" />
    </Routes>
  );
}
