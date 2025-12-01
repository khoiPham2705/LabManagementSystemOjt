import { useState } from "react";

import { TestSelect } from "@components/shared/selects";

import { useAppData } from "@services/data/context";

import usePromise from "react-use-promise";

import type { T_PatientDetails } from "@services/data/patients/type";

export function usePatientSelect() {
  const { patients } = useAppData();

  const [results, _error, status] = usePromise(() => patients.getAllPatients(), []);
  const [current, setCurrent] = useState<T_PatientDetails | null>(null);

  return {
    Component: (
      <TestSelect
        label="Patient"
        items={results ?? []}
        className="w-100"
        map={(item) => ({
          value: item.patientCode,
          label: item.fullName,
          display: (
            <div className="flex aictr spbtw">
              <div>
                <div className="text-primary">{item.fullName}</div>
                <div className="text-xs">{item.gender}</div>
              </div>

              <div className="badge badge-sm">{item.patientCode}</div>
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
