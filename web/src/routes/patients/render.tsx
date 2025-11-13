import { SearchInput } from "@components/custom";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import { useQuery } from "@hooks/use-query";

import { parsePhoneNum } from "@utils/parsers";
import { useRouteData } from "@utils/routes";
import { calculateAge } from "@utils/date";
import { format } from "@utils/date";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { filterByQueryDeep } from "@utils/filters";

import type { T_PatientDetails } from "@services/data/patients/type";
import CreatePatientPanel from "./panels/create-patient";
import { Link } from "react-router";
import { AppHeader } from "@utils/header";

export default function PatientsRender() {
  const data = useRouteData<T_PatientDetails[]>();

  const { query, setQuery, delaying, debouncedQuery } = useQuery(300);

  const createPanel = useSlideProps();

  //  useEffect(() => {
  //    if (!current) return editSlideController.close();
  //    editSlideController.open();
  //  }, [current]);

  const reload = () => data.loadData(true);

  const searching = delaying && query.length > 0;
  const showLoading = data.state === "reloading" || searching;

  const arr = data.data ?? [];
  const renderArr = filterByQueryDeep(
    arr,
    searching ? debouncedQuery.trim() : query.trim()
  ).reverse();

  return (
    <>
      <AppHeader title={`Patients (${arr.length} patients)`} partial />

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
              New Patient
            </Button>
          </div>
        </div>

        <div className="flex-1">
          <MyTable
            renderArr={renderArr}
            columns={[
              {
                header: "Code",
                width: "w-30",
                render: (i) => i.patientCode,
                className: "tactr",
              },
              {
                header: "Full Name",
                width: "w-50",
                render: (i) => {
                  return (
                    <div>
                      <div className="font-bold">
                        {i.gender === "Male" ? "Mr" : "Ms"}. {i.fullName}
                      </div>

                      <Link to={i.patientCode} className="link link-info link-hover">
                        View details
                      </Link>
                    </div>
                  );
                },
              },
              {
                header: "Date of birth",
                width: "w-42",
                render(i) {
                  return (
                    <div>
                      <div>{format(i.dateOfBirth, "MM/dd/yyyy")}</div>
                      <div>Age: {calculateAge(i.dateOfBirth)}</div>
                    </div>
                  );
                },
                className: "tactr",
              },
              {
                header: "Contact Info",
                width: "auto",
                render(i) {
                  return (
                    <div className="info-line-block">
                      <div>
                        <span>
                          <Icon name="home" />
                          {" Address:"}
                        </span>
                        {i.address}
                      </div>
                      <div>
                        <span>
                          <Icon name="email" />
                          {" Email:"}
                        </span>
                        {i.email}
                      </div>
                      <div>
                        <span>
                          <Icon name="phone" /> {" Phone:"}
                        </span>
                        0{parsePhoneNum(i.phone).number}
                      </div>
                    </div>
                  );
                },
              },
              {
                header: "Last tested",
                width: "w-30",
                render(item) {
                  return (
                    <div>
                      {format(item.lastTestDate, "MM/dd/yyyy")}
                      <div>{format(item.lastTestDate, "hh:mm:ss ")}</div>
                    </div>
                  );
                },
                className: "tactr",
              },
            ]}
            headerClassName="p-4 gap-2 bg-base-content/10 backdrop-blur-xl"
            rowProps={() => ({ className: "p-4 gap-2 select-text" })}
          />
        </div>

        <div className="flex aictr jcctr gap-8 text-sm">
          <div>
            Showing {renderArr.length} out of {arr.length} entries
          </div>
          |
          <div className="text-base-content/65">
            Last fetched at {format(data.timestamp)}
          </div>
        </div>
      </div>

      <SlidePanelWrapper controller={createPanel}>
        <CreatePatientPanel />
      </SlidePanelWrapper>
    </>
  );
}
