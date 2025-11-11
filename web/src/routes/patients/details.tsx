import { useEffect, useState } from "react";

import { TableInfoDisplay } from "@components/shared/table-info";
import { Button } from "@components/shared/buttons";
import { MyTable } from "@components/shared/tables";
import { Icon } from "@components/icons/google";

import { useAppData } from "@services/data/context";
import type { T_MedicalRecord, T_PatientDetails } from "@services/data/patients/type";

import { parseErrorMessage, parsePhoneNum } from "@utils/parsers";
import { format, formatDistanceStrict } from "@utils/date";
import { useRouteData } from "@utils/routes";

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
  const { patients } = useAppData();

  const [medicalRecords, setMedicalRecords] = useState<Results<T_MedicalRecord[]>>({
    type: "init",
    data: null,
  });

  const data = useRouteData<T_PatientDetails>();
  const info = data.data;

  const code = info.patientCode || "";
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
    patients.getMedicalRecordsFromPatient(code).then(handleSuccess).catch(handleError);

    return () => {
      request.valid = false;
      setMedicalRecords({ type: "init", data: null });
    };
  }, [code]);

  return (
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
              <Button className="btn-accent" icon="person_edit">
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

          <Button icon="add" className="btn-primary py-3">
            New Record
          </Button>
        </div>
        <MedicalRecordDisplay records={medicalRecords} />
      </div>
    </div>
  );
}

function MedicalRecordDisplay(props: { records: Results<T_MedicalRecord[]> }) {
  const { type, data } = props.records;

  if (type === "loading") {
    return (
      <div className="flex aictr jcctr min-h-32">
        <span className="loading loading-dots"></span>
      </div>
    );
  }

  if (type === "error") {
    return (
      <div className="flex aictr jcctr min-h-32">
        <span className="">Error: {parseErrorMessage(data)}</span>
      </div>
    );
  }

  if (type === "init") {
    return "";
  }

  if (!data.length) {
    return (
      <div className="m-auto tactr">
        <Icon name="mood_bad" className="mb-4" size={40} />
        <div>No medical records found</div>
      </div>
    );
  }

  return (
    <>
      <MyTable
        renderArr={data}
        columns={[
          {
            header: "Record Code",
            width: "w-36",
            className: "tactr",
            render(i) {
              return i.medicalRecordCode;
            },
          },

          {
            width: "w-64",
            header: "Visit Date",
            render(i) {
              return (
                <div>
                  <div>{format(i.visitDate, "EEEE, MMMM dd, yyyy")}</div>
                  <div>
                    {format(i.visitDate, "hh:mm:ss")} (
                    {formatDistanceStrict(i.visitDate, new Date())} ago)
                  </div>
                </div>
              );
            },
          },

          {
            header: "Information",
            width: "auto",
            render(i) {
              return (
                <div className="whitespace-pre-line">
                  <div className="text-base-content/65">Clinical Notes</div>
                  <div>{i.clinicalNotes}</div>
                  <br />

                  <div className="text-base-content/65">Doctor's diagnosis</div>
                  <div>{i.diagnosis}</div>
                </div>
              );
            },
          },
        ]}
        headerClassName="p-4 gap-4 bg-base-content/10 backdrop-blur-xl"
        rowProps={() => ({ className: "p-4 gap-4 select-text" })}
      />
      <div className="flex aictr jcctr gap-8 text-sm">End of list</div>
    </>
  );
}
