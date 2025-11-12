import { MedicalRecordsDisplay } from "@components/custom/medical-records-display";
import { MyTable } from "@components/shared/tables";
import { useAppData } from "@services/data/context";
import type { T_MedicalRecord } from "@services/data/patients/type";

import { CustomRouteElement, useRouteData } from "@utils/routes";

export default function MedicalRecordList() {
  const { patients } = useAppData();

  async function loader() {
    return patients.getMedicalRecords();
  }

  return <CustomRouteElement element={<Render />} loader={loader} />;
}

function Render() {
  const data = useRouteData<T_MedicalRecord[]>();

  const arr = data.data ?? [];

  return (
    <div className="content-wrapper p-4">
      <MedicalRecordsDisplay records={arr} type={data.state} />
    </div>
  );
}
