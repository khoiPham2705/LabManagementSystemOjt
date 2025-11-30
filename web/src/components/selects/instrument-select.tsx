import { useState } from "react";

import { TestSelect } from "@components/shared/selects";

import { useAppData } from "@services/data/context";
import type { T_Instrument } from "@services/data/warehouse/type";

import usePromise from "react-use-promise";

export function useInstrumentSelect() {
  const { warehouse } = useAppData();

  const [results, _error, status] = usePromise(() => warehouse.getAllInstruments(), []);
  const [current, setCurrent] = useState<T_Instrument | null>(null);

  return {
    Component: (
      <TestSelect
        label="Instrument"
        items={results ?? []}
        className="w-100"
        map={(item) => ({
          value: item.id,
          label: item.name,
          display: (
            <div className="flex aictr spbtw">
              <div>
                <div className="text-primary">{item.name}</div>
                <div className="text-xs">{item.instrumentCode}</div>
              </div>

              <div className="badge badge-sm">{item.status}</div>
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
