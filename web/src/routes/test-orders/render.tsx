import { MyTable } from "@components/shared/tables";

import { useQuery } from "@hooks/use-query";

import type { T_TestOrderDetails } from "@services/data/test-orders/type";

import { useRouteData } from "@utils/routes";
import { format } from "@utils/date";
import { filterByQueryDeep } from "@utils/filters";
import { SearchInput } from "@components/custom";
import { Button } from "@components/shared/buttons";

export default function ListRender() {
  const data = useRouteData<T_TestOrderDetails[]>();

  const arr = data.data ?? [];

  const { query, setQuery, delaying, debouncedQuery } = useQuery(300);

  //  useEffect(() => {
  //    if (!current) return editSlideController.close();
  //    editSlideController.open();
  //  }, [current]);

  const reload = () => data.loadData(true);

  const searching = delaying && query.length > 0;
  const showLoading = data.state === "reloading" || searching;

  const renderArr = filterByQueryDeep(
    arr,
    searching ? debouncedQuery.trim() : query.trim()
  );

  return (
    <div className="content-wrapper p-4">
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

          {/* <Button className="btn-primary" icon="add">
            New Test Order
          </Button> */}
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
              header: "Status",
              className: "tactr",
              render: (item) => {
                const statusColors: Record<string, string> = {
                  Completed: "badge-success",
                  Pending: "badge-warning",
                  Reviewed: "badge-info",
                };

                const color = statusColors[item.status] ?? "badge-neutral";
                return <span className={`badge w-9/10 ${color}`}>{item.status}</span>;
              },
              width: "w-35",
            },
            {
              header: "Last updated at",
              render: (item) => (
                <div>
                  <div>{format(item.createdAt)}</div>
                  <div className="text-base-content/65">{item.createdBy}</div>
                </div>
              ),
              width: "w-50",
            },
            {
              header: "Created at",
              render: (item) => (
                <div>
                  <div>{format(item.createdAt)}</div>
                  <div className="text-base-content/65">{item.createdBy}</div>
                </div>
              ),
              width: "w-50",
            },
          ]}
          headerClassName="p-4 gap-4 bg-base-content/10 backdrop-blur-xl"
          rowProps={() => ({ className: "p-4 gap-4 select-text" })}
        />
      </div>
    </div>
  );
}
