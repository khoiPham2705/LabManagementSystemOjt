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
import { useAppData } from "@services/data/context";

const parseNull = (s: string | null) => (s && s !== "null" ? s : "System");

function format(...params: Parameters<typeof fm>) {
  try {
    return fm(...params);
  } catch {
    return "-";
  }
}

export function InstrumentsRender() {
  const { auth } = useAppData();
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
  const renderArr = filterByQueryDeep(
    arr,
    searching ? debouncedQuery.trim() : query.trim()
  );

  return (
    <>
      <div className="content-wrapper m-4">
        <div className="pr-4 my-2 flex aictr gap-16 spbtw">
          <div className="max-w-90 w-5/10">
            <SearchInput onSubmit={reload} onValue={setQuery} />
          </div>

          <div
            className="p-2 flex aictr gap-4 text-sm"
            style={{ opacity: showLoading ? 1 : 0 }}
          >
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
                width: "w-42",
                className: "tactr px-2 gap-2",
              },
              {
                header: "Instrument Name",
                render: (item) => {
                  const actionBy = parseNull(item.createdBy);
                  return (
                    <div>
                      <sub className="text-base-content/65">ID: {item.id}</sub>
                      <div className="font-bold">{item.name}</div>
                      {!actionBy || (
                        <div>
                          Created by: {auth.getUserCached(actionBy)?.fullName || "System"}
                        </div>
                      )}
                    </div>
                  );
                },
                width: "auto",
                className: "max-w-120 pl-4",
              },
              {
                width: "w-32",
                render: (item) => <OverviewHover list={item.reagents as any} />,
                header: "Reagents",
                className: "tactr",
              },
              {
                width: "w-32",
                render: (item) => <OverviewHover list={item.configurations} />,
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
                  const actionBy = parseNull(item.lastModeChange.user);

                  return (
                    <div>
                      <div>
                        {auth.getUserCached(actionBy)?.fullName || "System"}
                        {" @ "}{" "}
                        {format(item.lastModeChange.time, "MM/dd/yyyy - hh:mm:ss")}
                      </div>
                      <div>Reason: {item.lastModeChange.reason}</div>
                    </div>
                  );
                },
                width: "auto",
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
  const renderArr = filterByQueryDeep(
    arr,
    searching ? debouncedQuery.trim() : query.trim()
  );

  return (
    <>
      <div className="content-wrapper m-4">
        <div className="pr-4 my-2 flex aictr gap-16 spbtw">
          <div className="max-w-90 w-5/10">
            <SearchInput onSubmit={reload} onValue={setQuery} />
          </div>

          <div
            className="p-2 flex aictr gap-4 text-sm"
            style={{ opacity: showLoading ? 1 : 0 }}
          >
            <span className="loading loading-sm"></span>
            Syncing data with server . . .
          </div>

          <div className="flex gap-2 *:py-3">
            <Button loading={showLoading} icon="refresh" onClick={reload}>
              Refresh
            </Button>

            <Button
              className="btn-primary"
              icon="add"
              onClick={createSlideController.open}
            >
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
                      By {parseNull(i.createdBy)}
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
                    <div className="text-base-content/65">
                      By {parseNull(i.updatedBy)}
                    </div>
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

function OverviewHover(props: {
  list: { name: string; value: string; description: string }[];
}) {
  return (
    <div className="dropdown dropdown-hover dropdown-end dropdown-left">
      <label tabIndex={0} className="btn btn-ghost m-1">
        {props.list.length}
      </label>
      {!props.list.length || (
        <div
          tabIndex={0}
          className="dropdown-content p-2 shadow bg-base-300 rounded-box min-w-60"
        >
          <div className="m-2 font-bold text-base-content/65">Configuration details</div>
          {props.list.map((c, i) => (
            <div className="pr-12 btn text-left!">
              <div className="font-bold">
                {i + 1}. {c.description}: ({c.value})
              </div>
              {"•"}
              <div className="text-base-content/65">{c.name}</div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
