import { Route, Routes } from "react-router";

import BuidlingInProgressPanel from "@layouts/single/in-progress";

import AccountsAndRolesRouteItem from "./accounts-and-roles";
import AccountDetailsRouteItem from "./accounts";
import MonitorRouteItem from "./monitor";
import ReagentsRouteItem from "./reagents";
import PatientsRouteItem from "./patients";

export default function ApplicationRoutes() {
  return (
    <Routes>
      <Route element={<AccountsAndRolesRouteItem />} path="/accounts_and_roles" />
      <Route element={<AccountDetailsRouteItem />} path="/accounts/*" />

      <Route element={<PatientsRouteItem />} path="/patients/*" />

      <Route element={<MonitorRouteItem />} path="/monitor/*" />
      <Route element={<ReagentsRouteItem />} path="/reagents/*" />
      <Route element={<BuidlingInProgressPanel />} path="*" />
    </Routes>
  );
}
