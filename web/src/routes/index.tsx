import { Route, Routes } from "react-router";

import BuidlingInProgressPanel from "@layouts/single/in-progress";

import AccountsAndRolesRouteItem from "./accounts-and-roles";
import AccountDetailsRouteItem from "./accounts";
import MonitorRouteItem from "./monitor";
import ReagentsRouteItem from "./reagents";
import PatientsRouteItem from "./patients";
import InstrumentsRouteItem from "./instruments";
import MedicalRecordRouteItem from "./medical-records";
import TestOrdersRouteItem from "./test-orders";

export default function ApplicationRoutes() {
  return (
    <Routes>
      <Route element={<AccountsAndRolesRouteItem />} path="/accounts_and_roles" />
      <Route element={<AccountDetailsRouteItem />} path="/accounts/*" />

      <Route element={<PatientsRouteItem />} path="/patients/*" />
      <Route element={<MedicalRecordRouteItem />} path="/medical-records/*" />

      <Route element={<TestOrdersRouteItem />} path="/test_orders/*" />

      <Route element={<ReagentsRouteItem />} path="/reagents/*" />

      <Route element={<InstrumentsRouteItem />} path="/instruments/*" />

      <Route element={<MonitorRouteItem />} path="/monitor/*" />

      <Route element={<BuidlingInProgressPanel />} path="*" />
    </Routes>
  );
}
