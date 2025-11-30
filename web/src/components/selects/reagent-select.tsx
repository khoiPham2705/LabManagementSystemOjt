import { useState } from "react";

import { TestSelect } from "@components/shared/selects";

import { useAppData } from "@services/data/context";

import usePromise from "react-use-promise";

import type { T_ReagentInfo } from "@services/data/reagents/type";

export function useReagentSelect() {
  const { instrument } = useAppData();

  const [results, _error, status] = usePromise(() => instrument.getAllAgents(), []);
  const [current, setCurrent] = useState<T_ReagentInfo | null>(null);

  return {
    Component: (
      <TestSelect
        label="Reagent"
        items={results ?? []}
        className="w-100"
        map={(item) => ({
          value: item.id,
          label: item.name,
          display: (
            <div className="flex aictr spbtw">
              <div>
                <div className="text-primary">
                  [{item.reagentCode}] {item.name}
                </div>
                <div className="text-xs">{item.manufacturer?.manufacturer}</div>
              </div>

              <div className="badge badge-sm">Expires: {item.expirationDate}</div>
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
