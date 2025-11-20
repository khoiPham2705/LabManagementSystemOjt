import { MedicalRecordsDisplay } from "@components/custom/medical-records-display";

import { useAppData } from "@services/data/context";
import type { T_MedicalRecord } from "@services/data/patients/type";

import { CustomRouteElement, useRouteData } from "@utils/routes";

export default function MedicalRecordList() {
  const { medical_records } = useAppData();

  async function loader() {
    return medical_records.getMedicalRecords();
  }

  return <CustomRouteElement element={<Render />} loader={loader} />;
}

function Render() {
  const data = useRouteData<T_MedicalRecord[]>();

  const arr = data.data ?? [];

  return (
    <div className="content-wrapper p-4">
      <div className="flex-1 *:h-full">
        <MedicalRecordsDisplay records={arr} type={data.state} />
      </div>
    </div>
  );
}
