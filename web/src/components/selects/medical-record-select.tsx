import { useState } from "react";

import { TestSelect } from "@components/shared/selects";

import { useAppData } from "@services/data/context";

import type { T_MedicalRecord } from "@services/data/patients/type";
import usePromise from "react-use-promise";
import UserDisplay from "@components/custom/user-info";
import { format } from "@utils/date";

export function useMedicalRecordSelect() {
  const { medical_records } = useAppData();

  const [results, _error, status] = usePromise(() => medical_records.getMedicalRecords(), []);
  const [current, setCurrent] = useState<T_MedicalRecord | null>(null);

  return {
    Component: (
      <TestSelect
        label="Medical Record"
        items={results ?? []}
        className="w-100"
        map={(item) => ({
          value: item.medicalRecordId,
          label: item.diagnosis,
          display: (
            <div className="flex aictr spbtw">
              <div>
                <div className="text-primary">{item.diagnosis}</div>
                <div className="text-xs">
                  for {item.fullName}
                  {" by "}
                  <UserDisplay id={item.updatedBy} textOnly />
                </div>
              </div>

              <div className="badge badge-sm"> {format(item.visitDate)} </div>
            </div>
          ),
        })}
        onInput={(_, i) => setCurrent(i)}
        loading={status === "pending"}
      />
    ),
    Current: current,
  };
}
