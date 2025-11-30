// import { useMedicalRecordSelect } from "@components/selects/medical-record-select";
// import MedicalRecordCard from "@components/custom/medical-info-card";

// import { useInstrumentSelect } from "@components/selects/instrument-select";
// import InstrumentCard from "@components/custom/instrument-info-card";

// import { usePatientSelect } from "@components/selects/patient-select";
// import PatientCard from "@components/custom/patient-info-card";

import TestCatalogueCard from "@components/custom/test-catalogue-card";
import { useTestCatalogueSelect } from "@components/selects/test-catalogue-select";

export default function ZoneSelect() {
  // const Select = useInstrumentSelect();
  // const Select = usePatientSelect();
  // const Select = useMedicalRecordSelect();
  const Select = useTestCatalogueSelect();

  const current = Select.Current;

  return (
    <div className="w-full h-full flex aictr coll pt-32">
      <div className="*:w-140">{Select.Component}</div>

      <div className="*:w-140 *:bg-primary/10 mt-8">
        {!current || <TestCatalogueCard catalogue={current} />}
      </div>
    </div>
  );
}
