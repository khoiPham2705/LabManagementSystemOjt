import { AppHeader } from "@utils/header";

import MedicalRecordList from "./render";

export default function MedicalRecordRouteItem() {
  return (
    <>
      <AppHeader
        title="Medical Record"
        description="System medical records for patients"
        icon="patient_list"
      />

      <MedicalRecordList />
    </>
  );
}
