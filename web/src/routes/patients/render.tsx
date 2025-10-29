import type { T_PatientDetails } from "@services/data/patients/type";
import { useRouteData } from "@utils/routes";

export default function PatientsRender() {
  const { data } = useRouteData<T_PatientDetails[]>();

  return <div className="content-wrapper">
    
  </div>;
}
