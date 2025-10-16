import { useState } from "react";

import { FilterButton, SearchInput } from "@components/search";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";

import type { T_ReagentInfo } from "@services/data/reagents/type";

import { useRouteData } from "@utils/routes";

export function ReagentsRender() {
  const data = useRouteData<T_ReagentInfo[]>();

  const [query, setQuery] = useState("");
  function handleQuery(e: string) {
    setQuery(e);
  }

  function reload() {
    data.reload(true);
  }

  return (
    <div className="content-wrapper m-4">
      <div className="p-4 mt-4 flex aictr gap-16 spbtw">
        <div className="flex gap-4 flex-1">
          <div className="flex-1">
            <SearchInput onValue={handleQuery} />
          </div>
          <FilterButton />
        </div>
        <div>
          <div
            className="p-2 flex aictr gap-4 text-sm"
            style={{
              opacity: data.state === "reloading" ? 1 : 0,
            }}
          >
            <span className="loading loading-sm"></span>
            Syncing data with server . . .
          </div>
        </div>

        <div className="flex gap-2 *:py-3">
          <Button
            loading={data.state === "reloading"}
            className="btn-secondary"
            icon="refresh"
            onClick={reload}
          >
            Refresh
          </Button>
        </div>
      </div>

      <MyTable
        renderArr={data.data}
        columns={[
          {
            header: (
              <div>
                <div>Manufacturer</div>
                <sub>Catalog Code</sub>
              </div>
            ),
            render(item) {
              return (
                <div>
                  <div className="capitalize font-bold">{item.manufacturer}</div>
                  <sub>{item.catalogNumber}</sub>
                </div>
              );
            },
            width: "w-36",
            className: "tactr",
          },

          {
            header: "Code",
            render(item) {
              return item.reagentCode;
            },
            width: "w-32",
            className: "tactr",
          },

          {
            header: "Reagent Name",
            render(item) {
              return (
                <div>
                  <div className="text-[1.2em]">{item.name}</div>
                  <sub>{item.description}</sub>
                </div>
              );
            },
            width: "auto",
          },

          {
            header: "Expiration Date",
            render(item) {
              return item.expirationDate;
            },
            width: "w-40",
            className: "tactr",
          },

          {
            header: "Lot Number",
            render(item) {
              return item.lotNumber;
            },
            width: "w-40",
            className: "tactr",
          },
        ]}
        rowProps={() => ({
          className: "py-4 aictr gap-2",
        })}
        headerClassName="bg-base-content/10 backdrop-blur-xl gap-2 py-4"
      />
    </div>
  );
}
