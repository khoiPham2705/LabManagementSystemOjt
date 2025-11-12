import { format, formatDistanceStrict } from "@utils/date";

import { Icon } from "@components/icons/google";
import { MyTable } from "@components/shared/tables";

import { parseErrorMessage } from "@utils/parsers";

import type { T_MedicalRecord } from "@services/data/patients/type";
import { useQuery } from "@hooks/use-query";
import SearchInput from "./search-bar";
import { filterByQueryDeep } from "@utils/filters";
import { Button } from "@components/shared/buttons";

export function MedicalRecordsDisplay(props: {
  records: T_MedicalRecord[];
  type?: string;
}) {
  const { debouncedQuery, setQuery, delaying } = useQuery(500);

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

  if (!records?.length) {
    return (
      <div className="m-auto tactr">
        <Icon name="mood_bad" className="mb-4" size={40} />
        <div>No medical records found</div>
      </div>
    );
  }

  const reloading = type === "reloading" || delaying;
  const renderArr = filterByQueryDeep(records, debouncedQuery);

  return (
    <div className="flex coll h-full gap-2 pb-8">
      <div className="flex aictr gap-4">
        <div className="max-w-120 flex-1">
          <SearchInput onValue={setQuery} />
        </div>
        {!reloading || <span className="loading loading-spinner"></span>}

        <div className="flex-1"></div>

        <Button icon="add" className="btn-primary py-3">
          New Record
        </Button>
      </div>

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
              return (
                <div>
                  <div className="text-base-content/65">Patient</div>
                  <div>
                    {i.fullName} ({i.patientCode})
                  </div>
                  <br />

                  <div className="text-base-content/65">Visit date</div>
                  <div>{format(i.visitDate, "EEEE, MMMM dd, yyyy")}</div>
                  <div>
                    {format(i.visitDate, "hh:mm:ss")} (
                    {formatDistanceStrict(i.visitDate, new Date())} ago)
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

                  <div className="btn btn-sm">
                    View test results ({i.testResultIds.length} test)
                  </div>
                </div>
              );
            },
          },
        ]}
        headerClassName="p-4 gap-4 bg-base-content/10 backdrop-blur-xl"
        rowProps={() => ({ className: "p-4 gap-4 select-text" })}
      />
    </div>
  );
}
