import { useNavigate } from "react-router";

import { TestOrderStatusBadge } from "@components/custom/status-badge";
import { SearchInput } from "@components/custom";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";

import { useQuery } from "@hooks/use-query";

import { useAppData } from "@services/data/context";
import type { T_TestOrderDetails } from "@services/data/test-orders/type";

import { filterByQueryDeep } from "@utils/filters";
import { useRouteData } from "@utils/routes";
import { AppHeader } from "@utils/header";
import { format } from "@utils/date";
import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { TestOrderFormPanel } from "./panels";
import UserDisplay from "@components/custom/user-info";

export default function ListRender() {
  const { auth } = useAppData();

  const data = useRouteData<T_TestOrderDetails[]>();
  const navigate = useNavigate();

  const arr = data.data ?? [];

  const { query, setQuery, delaying, debouncedQuery } = useQuery(300);

  //  useEffect(() => {
  //    if (!current) return editSlideController.close();
  //    editSlideController.open();
  //  }, [current]);

  const controller = useSlideProps();

  const reload = () => data.loadData(true);

  const searching = delaying && query.length > 0;
  const showLoading = data.state === "reloading" || searching;

  const renderArr = filterByQueryDeep(
    arr,
    searching ? debouncedQuery.trim() : query.trim()
  );

  return (
    <>
      <div className="content-wrapper p-4">
        <AppHeader
          title={`Test Orders`}
          description="System test orders"
          icon="experiment"
        />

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

            <Button className="btn-primary" icon="add" onClick={controller.open}>
              New Test Order
            </Button>
          </div>
        </div>

        <div className="flex-1">
          <MyTable
            renderArr={renderArr}
            columns={[
              {
                header: "Code",
                className: "tactr",
                render: (item) => (
                  <div>
                    <div>{item.orderCode}</div>
                    <div>{item.medicalRecordCode}</div>
                  </div>
                ),
                width: "w-28",
              },
              {
                header: "Patient Name",
                render: (item) => (
                  <div>
                    <div>
                      <span className="text-base-content/65">[{item.patientCode}] </span>
                      <span>{item.patientName}</span>
                    </div>
                    <pre className="whitespace-pre-line *:m-0.5 font-bold">
                      {item.testTypes.map((c) => (
                        <span className="badge badge-info badge-sm rounded-md">{c}</span>
                      ))}
                    </pre>
                  </div>
                ),
                width: "auto",
              },
              {
                header: "Results",
                width: "w-12",
                className: "tactr",
                render(item) {
                  return item.testResultIds.length;
                },
              },
              {
                header: "Status",
                className: "tactr",
                render: (item) => {
                  return <TestOrderStatusBadge status={item.status} />;
                },
                width: "w-35",
              },
              {
                header: "Last updated at",
                render: (item) => (
                  <div>
                    <div>{format(item.updatedAt)}</div>
                  </div>
                ),
                width: "w-64",
              },
              {
                header: "Created at",
                render: (item) => (
                  <div>
                    <div>{format(item.createdAt)}</div>
                    <div className="text-base-content/65">
                      <UserDisplay id={item.createdBy} textOnly />
                    </div>
                  </div>
                ),
                width: "w-64",
              },
            ]}
            headerClassName="p-4 gap-4 bg-base-content/10 backdrop-blur-xl"
            rowProps={(item) => ({
              className: "p-4 gap-4 select-text",
              onDoubleClick: () => navigate("/test_orders/" + item.id),
            })}
          />
        </div>
      </div>

      <SlidePanelWrapper controller={controller}>
        <TestOrderFormPanel />
      </SlidePanelWrapper>
    </>
  );
}
