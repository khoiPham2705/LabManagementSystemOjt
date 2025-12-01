import { useState } from "react";

import { TestSelect } from "@components/shared/selects";

import { useAppData } from "@services/data/context";

import usePromise from "react-use-promise";

import type { T_CatalogueDetails } from "@services/data/test-orders/type";

export function useTestCatalogueSelect(filter: (v: T_CatalogueDetails) => boolean) {
  const { test_orders } = useAppData();

  const [results, _error, status] = usePromise(async () => {
    const l = await test_orders.getTestCatalogues(false);
    return l.filter(filter);
  }, []);
  const [current, setCurrent] = useState<T_CatalogueDetails | null>(null);

  return {
    Component: (
      <TestSelect
        label="Test Catalogue"
        items={results ?? []}
        className="w-100"
        map={(item) => ({
          value: item.testCode,
          label: `[${item.abbreviation}] ${item.fullName}`,
          display: (
            <div className="flex aictr spbtw">
              <div className="flex-1">
                <div className="text-primary">
                  [{item.abbreviation}] {item.fullName}
                </div>
                <div className="text-xs line-clamp-1 pr-8 opacity-65">{item.description}</div>
              </div>

              <div className="badge badge-sm">{item.testCode}</div>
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
