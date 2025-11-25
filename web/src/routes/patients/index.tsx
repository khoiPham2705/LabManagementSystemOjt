import { Route, Routes } from "react-router";

import { useAppData } from "@services/data/context";

import { CustomRouteElement } from "@utils/routes";
import { AppHeader } from "@utils/header";
import type { T_CompLoader } from "@utils/routes/type";

import PatientsRender from "./render";
import PatientDetails from "./details";

export default function PatientsRouteItem() {
  return (
    <Routes>
      <Route path="/:id" element={<PatientDetailsRoute />} />
      <Route path="*" element={<PatientListRoute />} />
    </Routes>
  );
}

function PatientDetailsRoute() {
  const { patients } = useAppData();

  async function loader(params: T_CompLoader) {
    const { id = "" } = params.params as any;
    return patients.getPatientFromCode(id);
  }

  return (
    <>
      <AppHeader
        title="Patient Information"
        description="System's Recorded Patients"
        icon="people"
      />

      <CustomRouteElement loader={loader} element={<PatientDetails />} />
    </>
  );
}

function PatientListRoute() {
  const { patients } = useAppData();

  function loader() {
    return patients.getAllPatients();
  }

  return (
    <>
      <AppHeader
        title="Patients"
        description="System's Recorded Patients"
        icon="people"
      />

      <CustomRouteElement element={<PatientsRender />} loader={loader} />
    </>
  );
}
