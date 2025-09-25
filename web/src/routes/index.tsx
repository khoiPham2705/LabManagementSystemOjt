import { Route, Routes } from "react-router";

import AccountsRouteItem from "./accounts";

export default function ApplicationRoutes() {
  return (
    <Routes>
      <Route element={<AccountsRouteItem />} path="/accounts" />
      <Route element={<LaboratoryRouteItem />} path="/laboratory" />
    </Routes>
  );
}
