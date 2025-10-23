import { useAppData } from "@services/data/context";
import { AppHeader } from "@utils/header";
import { CustomRouteElement } from "@utils/routes";
import PatientsRender from "./render";

export default function PatientsRouteItem() {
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
