import { use, useEffect, useState } from "react";
import { Link, useLocation } from "react-router";

import { Icon } from "@components/icons/google";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";

import type { T_MedicalRecord } from "@services/data/patients/type";

import { useQuery } from "@hooks/use-query";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { format, formatDistanceStrict } from "@utils/date";
import { parseErrorMessage } from "@utils/parsers";
import { filterByQueryDeep } from "@utils/filters";

import SearchInput from "./search-bar";

import CreateMedicalRecordPanel from "@layouts/slide-panels/create-medical-record";
import EditMedicalRecordPanel from "@layouts/slide-panels/edit-medical-record";

export function MedicalRecordsDisplay(props: {
  records: T_MedicalRecord[];
  type?: string;
}) {
  const location = useLocation();

  const { debouncedQuery, setQuery, delaying } = useQuery(500);

  const createPanel = useSlideProps();
  const editPanel = useSlideProps();

  const [current, setCurrent] = useState<T_MedicalRecord | null>(null);
  useEffect(() => {
    if (current) editPanel.open();
  }, [current]);

  const { type, records = [] } = props;

  if (type === "loading") {
    return (
      <div className="flex aictr jcctr min-h-32">
        <span className="loading loading-dots"></span>
      </div>
    );
  }

  if (type === "error") {
    return (
      <div className="flex aictr jcctr min-h-32">
        <span className="">Error: {parseErrorMessage(records)}</span>
      </div>
    );
  }

  if (type === "init") {
    return "";
  }

  const reloading = type === "reloading" || delaying;
  const renderArr = filterByQueryDeep(records, debouncedQuery);

  return (
    <>
      <div className="flex coll gap-2">
        <div className="flex aictr gap-4">
          <div className="max-w-120 flex-1">
            <SearchInput onValue={setQuery} />
          </div>
          {!reloading || <span className="loading loading-spinner"></span>}

          <div className="flex-1"></div>

          <Button icon="add" className="btn-primary py-3" onClick={createPanel.open}>
            New Record
          </Button>
        </div>

        <div className="flex-1">
          {!records?.length ? (
            <div className="m-auto tactr">
              <Icon name="mood_bad" className="mb-4" size={40} />
              <div>No medical records found</div>
            </div>
          ) : (
            <MyTable
              renderArr={renderArr}
              columns={[
                {
                  header: "Record Code",
                  width: "w-36",
                  className: "tactr",
                  render(i) {
                    return i.medicalRecordCode;
                  },
                },

                {
                  width: "w-64",
                  header: "Visit Date",
                  render(i) {
                    const patPath = `/patients/${i.patientCode}`;

                    return (
                      <div className="*:my-4">
                        {location.pathname.endsWith(patPath) || (
                          <div>
                            <div className="text-base-content/65">Patient</div>
                            <Link className="link link-info link-hover" to={patPath}>
                              {i.fullName} ({i.patientCode})
                            </Link>
                          </div>
                        )}

                        <div>
                          <div className="text-base-content/65">Visit date</div>
                          <div>{format(i.visitDate, "EEEE, MMMM dd, yyyy")}</div>
                          <div>
                            {format(i.visitDate, "hh:mm:ss")} (
                            {formatDistanceStrict(i.visitDate, new Date())} ago)
                          </div>
                        </div>
                      </div>
                    );
                  },
                },

                {
                  header: "Information",
                  width: "auto",
                  render(i) {
                    return (
                      <div className="whitespace-pre-line">
                        <div className="text-base-content/65">Clinical Notes</div>
                        <div>{i.clinicalNotes}</div>
                        <br />

                        <div className="text-base-content/65">Doctor's diagnosis</div>
                        <div>{i.diagnosis}</div>
                        <br />

                        <div className="flex aictr gap-2">
                          <div className="btn btn-sm">
                            View test results ({i.testResultIds.length} test)
                          </div>
                          <div className="btn btn-sm" onClick={() => setCurrent(i)}>
                            Edit info
                          </div>
                        </div>
                      </div>
                    );
                  },
                },
              ]}
              headerClassName="p-4 gap-4 bg-base-content/10 backdrop-blur-xl"
              rowProps={() => ({
                className: "p-4 gap-4 select-text",
              })}
            />
          )}
        </div>

        <div className="text-sm tactr bg-base-200 p-4 rounded-b-box">
          Showing {renderArr.length} out of {records.length} entries
        </div>
      </div>

      <SlidePanelWrapper controller={createPanel}>
        <CreateMedicalRecordPanel />
      </SlidePanelWrapper>

      <SlidePanelWrapper controller={editPanel}>
        <EditMedicalRecordPanel value={current} />
      </SlidePanelWrapper>
    </>
  );
}
