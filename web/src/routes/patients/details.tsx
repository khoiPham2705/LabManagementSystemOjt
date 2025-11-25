import { useEffect, useState } from "react";

import { MedicalRecordsDisplay } from "@components/custom/medical-records-display";
import { TableInfoDisplay } from "@components/shared/table-info";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import { useAppData } from "@services/data/context";
import type { T_MedicalRecord, T_PatientDetails } from "@services/data/patients/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";
import { parsePhoneNum } from "@utils/parsers";
import { format } from "@utils/date";

import EditPatientPanel from "./panels/edit-patient";

type Results<T> =
  | {
      type: "error";
      data: any;
    }
  | {
      type: "success";
      data: T;
    }
  | {
      type: "loading";
      data: null;
    }
  | {
      type: "init";
      data: null;
    };

export default function PatientDetails() {
  const { patients, medical_records } = useAppData();
  const editPanel = useSlideProps();

  const [medicalRecords, setMedicalRecords] = useState<Results<T_MedicalRecord[]>>({
    type: "init",
    data: null,
  });

  const data = useRouteData<T_PatientDetails>();
  const info = data.data;

  const code = info.patientCode || "";
  const stamp = data.timestamp;

  useEffect(() => {
    if (!code) return;

    const request = { valid: true };

    function handleSuccess(data: T_MedicalRecord[]) {
      if (!request.valid) return;

      setMedicalRecords({ type: "success", data });
    }

    function handleError(data: any) {
      if (!request.valid) return;

      setMedicalRecords({ type: "error", data });
    }

    setMedicalRecords({ type: "loading", data: null });
    medical_records
      .getMedicalRecordsFromPatient(code)
      .then(handleSuccess)
      .catch(handleError);

    return () => {
      request.valid = false;
      setMedicalRecords({ type: "init", data: null });
    };
  }, [code, stamp]);

  function openPanel() {
    editPanel.open();
  }

  return (
    <>
      <div className="content-wrapper">
        <div className="overflow-y-auto p-6 h-full">
          <div className="flex gap-4">
            <div className="flex coll gap-2 p-6 rounded-box bg-base-300 shadow-md w-3/10">
              <div className="text-base-content/60">Patient Details</div>
              <div className="text-3xl font-semibold">{info.fullName}</div>
              <div className="text-md">{info.email}</div>

              <div className="flex-1"></div>

              <div>Patient Code</div>
              <div className="text-xl font-bold">{info.patientCode}</div>

              <div className="flex aictr gap-2 *:flex-1 *:py-3 mt-4">
                <Button className="btn-accent" icon="person_edit" onClick={openPanel}>
                  Edit
                </Button>
              </div>
            </div>

            <div className="flex-1">
              <TableInfoDisplay
                rows={[
                  { icon: "transgender", name: "Gender", value: info.gender },
                  { icon: "email", name: "Email", value: info.email },
                  { icon: "home", name: "Home Address", value: info.address },

                  {
                    icon: "phone",
                    name: "Phone Number",
                    value: "0" + parsePhoneNum(info.phone).number,
                  },

                  {
                    icon: "experiment",
                    name: "Last test date",
                    value: format(info.lastTestDate, "EEEE, MMMM dd, yyyy - hh:mm:ss"),
                  },

                  {
                    icon: "manage_history",
                    name: "Created at",
                    value: format(info.createdAt),
                  },

                  {
                    icon: "manage_history",
                    name: "Updated at",
                    value: format(info.updatedAt),
                  },
                ]}
              />
            </div>
          </div>

          <div className="h-8"></div>

          <div className="py-4 flex aictr spbtw">
            <div className="text-xl font-bold flex aictr gap-2">
              <Icon name="medical_information" />
              <div>Medical Record | {medicalRecords?.data?.length ?? "-"} record</div>
            </div>
          </div>

          <MedicalRecordsDisplay
            records={medicalRecords.data ?? []}
            type={medicalRecords.type}
            defaultPatientCode={info.patientCode}
          />
        </div>
      </div>

      <SlidePanelWrapper controller={editPanel}>
        <EditPatientPanel value={info} />
      </SlidePanelWrapper>
    </>
  );
}
