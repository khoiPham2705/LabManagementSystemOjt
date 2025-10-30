import CreateReagents from "@layouts/slide-panels/create-reagents";

import { FilterButton, SearchInput } from "@components/search";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";

import type { T_ReagentInfo } from "@services/data/reagents/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";
import { formatDistanceStrict } from "date-fns";

export function ReagentsRender() {
  const data = useRouteData<T_ReagentInfo[]>();
  const controller = useSlideProps();

  function reload() {
    data.reload(true);
  }

  function create() {
    controller.open();
  }

  return (
    <div className="content-wrapper m-4">
      <div className="p-4 mt-4 flex aictr gap-16 spbtw">
        <div className="flex gap-4 flex-1">
          <div className="flex-1">
            <SearchInput onSubmit={reload} />
          </div>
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

          <Button className="btn-primary" icon="add" onClick={create}>
            Create Reagents
          </Button>
        </div>
      </div>

      <MyTable
        renderArr={data.data}
        columns={[
          {
            header: "Code",
            render(item) {
              return item.reagentCode;
            },
            width: "w-32",
            className: "tactr",
          },

          {
            header: (
              <div>
                <div>Manufacturer</div>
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
            width: "auto",
            className: "max-w-60",
          },

          {
            header: "Reagent Name",
            render(item) {
              return (
                <div>
                  <div className="font-bold">{item.name}</div>
                  <div className="line-clamp-2 whitespace-pre-line mt-2">
                    {item.description}
                  </div>
                </div>
              );
            },
            width: "auto",
          },

          {
            header: "Expiration Date",
            render(item) {
              return (
                <div>
                  <div>{item.expirationDate}</div>
                  <div className="font-bold">
                    {formatDistanceStrict(item.expirationDate, new Date())}
                  </div>
                </div>
              );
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
          className: "py-4 aictr gap-4 min-h-24",
        })}
        headerClassName="bg-base-content/10 backdrop-blur-xl gap-4 py-4"
      />

      <SlidePanelWrapper controller={controller}>
        <CreateReagents />
      </SlidePanelWrapper>
    </div>
  );
}
