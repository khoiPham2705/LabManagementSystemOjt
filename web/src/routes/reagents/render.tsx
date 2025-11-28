import { useEffect, useState } from "react";
import { format, formatDistanceStrict } from "@utils/date";

import CreateReagents from "@layouts/slide-panels/create-reagent-form";
import EditReagents from "@layouts/slide-panels/edit-reagent-form";

import { SearchInput } from "@components/custom";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";

import type { T_ReagentInfo } from "@services/data/reagents/type";

import { useQuery } from "@hooks/use-query";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { filterByQueryDeep } from "@utils/filters";
import { useRouteData } from "@utils/routes";

export function ReagentsRender() {
  const data = useRouteData<T_ReagentInfo[]>();
  const controller = useSlideProps();
  const controller2 = useSlideProps();

  const { debouncedQuery, setQuery, delaying, query } = useQuery(300);
  const [current, setCurrent] = useState<T_ReagentInfo | null>(null);

  useEffect(() => {
    if (!current) return controller.close();
    controller.open();
  }, [current]);

  function reload() {
    data.loadData(true);
  }

  function create() {
    controller2.open();
  }

  const searching = delaying && query.length > 0;
  const showLoading = data.state === "reloading" || searching;

  const arr = data.data ?? [];
  const renderArr = filterByQueryDeep(arr, searching ? debouncedQuery.trim() : query.trim());

  return (
    <>
      <div className="content-wrapper m-4">
        <div className="pr-4 my-2 flex aictr gap-16 spbtw">
          <div className="max-w-90 w-5/10">
            <SearchInput onSubmit={reload} onValue={setQuery} />
          </div>

          <div
            className="p-2 flex aictr gap-4 text-sm"
            style={{
              opacity: showLoading ? 1 : 0,
            }}
          >
            <span className="loading loading-sm"></span>
            Syncing data with server . . .
          </div>

          <div className="flex gap-2 *:py-3">
            <Button loading={showLoading} icon="refresh" onClick={reload}>
              Refresh
            </Button>

            <Button className="btn-primary" icon="add" onClick={create}>
              Create Reagents
            </Button>
          </div>
        </div>

        <div className="flex-1">
          <MyTable
            renderArr={renderArr}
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
                      <div className="capitalize">
                        <strong>{item.manufacturer?.manufacturer || <NA />}</strong>
                      </div>
                      <div>
                        {"Catalog: "}
                        <strong>{item.catalogNumber?.catalogNumber ?? <NA />}</strong>
                      </div>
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
                      <div className="font-bold text-primary">{item.name}</div>
                      <div className="line-clamp-2 whitespace-pre-line opacity-65">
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
                        {formatDistanceStrict(item.expirationDate, new Date())} left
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
                  return item.lotNumber?.lotNumber ?? <NA />;
                },
                width: "w-40",
                className: "tactr",
              },
            ]}
            rowProps={(item) => ({
              className: "py-4 aictr gap-4 min-h-24 select-text",
              onDoubleClick: () => setCurrent(item),
            })}
            headerClassName="bg-base-content/10 backdrop-blur-xl gap-4 py-4"
          />

          <SlidePanelWrapper controller={controller2}>
            <CreateReagents />
          </SlidePanelWrapper>
        </div>

        <div className="tactr">
          <div className="text-sm">
            Showing {renderArr.length} out of {arr.length} entries
          </div>
          <div className="text-xs">
            Last fetched at {format(data.timestamp, "MM/dd/yyyy - hh:mm:ss")}
          </div>
        </div>
      </div>

      <SlidePanelWrapper controller={controller}>
        <EditReagents defaultValue={current} />
      </SlidePanelWrapper>
    </>
  );
}

const NA = () => <span className="text-base-content/65">N/A</span>;
