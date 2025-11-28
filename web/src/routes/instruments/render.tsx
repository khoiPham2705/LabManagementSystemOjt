import { useEffect, useState } from "react";

import { format as fm } from "@utils/date";

import { InstrumentStatusBadge } from "@components/custom/status-badge";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";
import { SearchInput } from "@components/custom";

import { useQuery } from "@hooks/use-query";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { filterByQueryDeep } from "@utils/filters";
import { useRouteData } from "@utils/routes";

import type { T_InstrumentConfig, T_Instrument } from "@services/data/warehouse/type";

import CreateConfigPanel from "./panels/create-config";
import EditConfigPanel from "./panels/edit-config";
import CreateInstrumentsPanel from "./panels/create-instrument";
import EditInstrumentsPanel from "./panels/edit-instrument";
import UserDisplay from "@components/custom/user-info";
import LogDetails from "@components/custom/log-display";
import ReagentCard from "@components/custom/reagent-info-card";
import ConfigCard from "@components/custom/config-info-card";

function format(...params: Parameters<typeof fm>) {
  try {
    return fm(...params);
  } catch {
    return "-";
  }
}

export function InstrumentsRender() {
  const data = useRouteData<T_Instrument[]>();

  const { query, setQuery, delaying, debouncedQuery } = useQuery(300);

  const editPanel = useSlideProps();
  const createPanel = useSlideProps();

  const [current, setCurrent] = useState<T_Instrument | null>(null);

  useEffect(() => {
    if (!current) return;
    editPanel.open();
  }, [current]);

  useEffect(() => {
    if (editPanel.rendering) return;
    setCurrent(null);
  }, [editPanel.rendering]);

  const reload = () => data.loadData(true);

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

          <div className="p-2 flex aictr gap-4 text-sm" style={{ opacity: showLoading ? 1 : 0 }}>
            <span className="loading loading-sm"></span>
            Syncing data with server . . .
          </div>

          <div className="flex gap-2 *:py-3">
            <Button loading={showLoading} icon="refresh" onClick={reload}>
              Refresh
            </Button>

            <Button className="btn-primary" icon="add" onClick={createPanel.open}>
              Create Instruments
            </Button>
          </div>
        </div>

        <div className="flex-1">
          <MyTable
            renderArr={renderArr}
            columns={[
              {
                header: "Status",
                render(item) {
                  return (
                    <>
                      {item.instrumentCode}
                      <InstrumentStatusBadge item={item} />
                    </>
                  );
                },
                width: "w-42 **:[.status-badge]:w-full",
                className: "tactr px-2 gap-2",
              },
              {
                header: "Instrument Name",
                render: (item) => {
                  return (
                    <div>
                      <sub className="text-base-content/65">ID: {item.id}</sub>
                      <div className="font-bold">{item.name}</div>

                      <div className="opacity-65">
                        <UserDisplay id={item.createdBy} textOnly label="Created by: " />
                      </div>
                    </div>
                  );
                },
                width: "auto",
                className: "max-w-120 pl-4",
              },
              {
                width: "w-32",
                render: (item) => (
                  <OverviewHover title={item.reagents[0].reagentCode}>
                    <ReagentCard reagent={item.reagents[0]} />
                  </OverviewHover>
                ),
                header: "Reagents",
                className: "tactr",
              },
              {
                width: "w-32",
                render: (item) => (
                  <OverviewHover title={item.configurations[0].configCode}>
                    <ConfigCard config={item.configurations[0]} />
                  </OverviewHover>
                ),
                header: "Configs",
                className: "tactr",
              },
              {
                header: (
                  <div>
                    {"Last modified "}
                    <span className="text-base-content/65 text-xs">(mm/dd/yy)</span>
                  </div>
                ),
                render(item) {
                  return <LogDetails log={item.lastModeChange} />;
                },
                width: "auto",
                className: "text-center",
              },
            ]}
            rowProps={(item) => ({
              className: "py-4 aictr gap-4 min-h-20 select-text",
              onDoubleClick: () => setCurrent(item),
            })}
            headerClassName="bg-base-content/10 backdrop-blur-xl gap-4 py-4"
          />
        </div>

        <div className="flex aictr jcctr gap-8 text-sm">
          <div>
            Showing {renderArr.length} out of {arr.length} entries
          </div>
          |
          <div className="text-base-content/65">
            Last fetched at {format(data.timestamp, "MM/dd/yyyy - hh:mm:ss")}
          </div>
        </div>
      </div>

      <SlidePanelWrapper controller={createPanel}>
        <CreateInstrumentsPanel />
      </SlidePanelWrapper>

      <SlidePanelWrapper controller={editPanel}>
        <EditInstrumentsPanel values={current} />
      </SlidePanelWrapper>
    </>
  );
}

export function ConfigsRender() {
  const data = useRouteData<T_InstrumentConfig[]>();

  const { query, setQuery, delaying, debouncedQuery } = useQuery(300);

  const createSlideController = useSlideProps();
  const editSlideController = useSlideProps();

  const [current, setCurrent] = useState<T_InstrumentConfig | null>(null);

  useEffect(() => {
    if (!current) return;
    editSlideController.open();
  }, [current]);

  useEffect(() => {
    if (editSlideController.rendering) return;
    setCurrent(null);
  }, [editSlideController.rendering]);

  const reload = () => data.loadData(true);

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

          <div className="p-2 flex aictr gap-4 text-sm" style={{ opacity: showLoading ? 1 : 0 }}>
            <span className="loading loading-sm"></span>
            Syncing data with server . . .
          </div>

          <div className="flex gap-2 *:py-3">
            <Button loading={showLoading} icon="refresh" onClick={reload}>
              Refresh
            </Button>

            <Button className="btn-primary" icon="add" onClick={createSlideController.open}>
              Create Configuration
            </Button>
          </div>
        </div>

        <div className="flex-1">
          <MyTable
            renderArr={renderArr}
            columns={[
              {
                width: "w-32",
                render: (i) => i.configCode,
                header: "Code",
                className: "tactr",
              },
              {
                width: "auto",
                render: (i) => {
                  return (
                    <div>
                      <sub className="text-base-content/65">ID: {i?.id}</sub>
                      <div className="font-bold">{i.name}</div>
                      <div>└ {i.description}</div>
                    </div>
                  );
                },
                header: "Configuration",
                className: "min-w-60",
              },
              {
                header: "Value",
                render: (item) => item.value,
                width: "w-36",
                className: "tactr",
              },
              {
                width: "20%",
                render: (i) => (
                  <div>
                    <div>{format(i.createdAt, "MM/dd/yyyy - hh:mm:ss")}</div>
                    <div className="text-base-content/65">
                      <UserDisplay id={i.createdBy} />
                    </div>
                  </div>
                ),
                header: (
                  <div>
                    {"Created at "}
                    <span className="text-base-content/65 text-xs">(mm/dd/yy)</span>
                  </div>
                ),
              },
              {
                width: "20%",
                render: (i) => (
                  <div>
                    <div>{format(i.updatedAt, "MM/dd/yyyy - hh:mm:ss")}</div>
                    <UserDisplay id={i.createdBy} />
                  </div>
                ),
                header: (
                  <div>
                    {"Last modified "}
                    <span className="text-base-content/65 text-xs">(mm/dd/yy)</span>
                  </div>
                ),
              },
            ]}
            headerClassName="bg-base-content/10 backdrop-blur-xl gap-4 p-4"
            rowProps={(item) => ({
              className: "p-4 gap-4 select-text",
              onDoubleClick: () => setCurrent(item),
            })}
          />
        </div>

        <div className="flex aictr jcctr gap-8 text-sm">
          <div>
            Showing {renderArr.length} out of {arr.length} entries
          </div>
          |
          <div className="text-base-content/65">
            Last fetched at {format(data.timestamp, "MM/dd/yyyy - hh:mm:ss")}
          </div>
        </div>
      </div>

      <SlidePanelWrapper controller={createSlideController}>
        <CreateConfigPanel />
      </SlidePanelWrapper>

      <SlidePanelWrapper controller={editSlideController}>
        <EditConfigPanel value={current} />
      </SlidePanelWrapper>
    </>
  );
}

function OverviewHover(props: React.PropsWithChildren<{ title: string | number }>) {
  const modif = `*:min-w-128 *:bg-base-100/15 *:backdrop-blur-2xl *:*:[.card-body]:first:bg-primary/20`;
  const className = "translate-y-1/3 tooltip-content max-w-none bg-transparent";

  return (
    <div className="tooltip tooltip-left tooltip-primary">
      <div className={`${className} ${modif}`}>{props.children}</div>
      <button className="btn btn-primary btn-ghost">{props.title}</button>
    </div>
  );
}
