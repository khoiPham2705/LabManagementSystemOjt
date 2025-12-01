import { useEffect, useState } from "react";

import { TestOrderStatusBadge } from "@components/custom/status-badge";
import { TableInfoDisplay } from "@components/shared/table-info";

import { useAppData } from "@services/data/context";

import type {
  T_TestOrderDetails,
  T_TestResultDetails,
} from "@services/data/test-orders/type";

import { calculateAge, format } from "@utils/date";
import { useRouteData } from "@utils/routes";
import { parsePhoneNum } from "@utils/parsers";
import { AppHeader } from "@utils/header";
import TestResultsDisplay from "@components/custom/test-results";
import { SearchInput } from "@components/custom";
import { Button } from "@components/shared/buttons";
import UserDisplay from "@components/custom/user-info";

export function DetailsRender() {
  const { test_orders, auth } = useAppData();

  const data = useRouteData<T_TestOrderDetails>();
  const info = data.data;

  const [testResults, setTestResults] = useState<T_TestResultDetails[]>([]);
  const test_results_id = info.testResultIds.join(",");

  useEffect(() => {
    const request = { valid: true };

    if (!test_results_id) return;

    async function load() {
      const res = await test_orders.getTestResultsBatch(...info.testResultIds);
      if (!request.valid) return;

      setTestResults(res);
    }

    load();

    return () => {
      request.valid = false;
    };
  }, [test_results_id]);

  const createdDate = format(info.createdAt, "EEEE, MMMM dd, yyyy - hh:mm:ss");
  const updatedDate = format(info.updatedAt, "EEEE, MMMM dd, yyyy - hh:mm:ss");
  const orderCode = info.orderCode;

  const patientAge = calculateAge(info.dateOfBirth);

  return (
    <div className="content-wrapper p-4">
      <AppHeader
        title="Test Order Details"
        description={"Test ordered on " + createdDate}
        partial
      />

      <div className="flex-1 overflow-y-auto overflow-x-hidden">
        <div className="flex gap-4">
          <div className="flex coll gap-2 p-6 rounded-box bg-base-300 shadow-md w-3/10">
            <div className="text-base-content/60">Order details</div>
            <div className="text-3xl font-semibold">{orderCode}</div>

            <div className="*:badge-xl *:rounded-md">
              <TestOrderStatusBadge status={info.status} />
            </div>

            <div className="flex-1"></div>

            <div className="text-sm opacity-65">Created at</div>
            <div>
              <div>{createdDate}</div>
              <div>
                by <UserDisplay id={info.createdBy} />
              </div>
            </div>

            <div className="h-4"></div>

            <div className="text-sm opacity-65">Last modified</div>
            <div>{updatedDate}</div>
          </div>

          <div className="flex-1">
            <TableInfoDisplay
              rows={[
                { icon: "code", name: "Patient Code", value: info.patientCode },
                { icon: "person", name: "Name", value: info.patientName },
                { icon: "transgender", name: "Gender", value: info.gender },
                {
                  icon: "cake",
                  name: "Date of birth",
                  value: `${format(info.dateOfBirth, "MM/dd/yyyy")} (Age: ${patientAge})`,
                },

                {
                  icon: "phone",
                  name: "Phone Number",
                  value: "0" + parsePhoneNum(info.patientPhone).number,
                },

                {
                  icon: "email  ",
                  name: "Email",
                  value: info.patientEmail,
                },
              ]}
            />
          </div>
        </div>

        <div className="py-4 mt-4">
          <div className="flex aictr top-0 sticky z-1 bg-base-100">
            <div className="p-4 bg-base-content/5 rounded-box flex">
              <div className="w-2 h-12 bg-primary rounded-xl mr-4"></div>

              <div className="w-64">
                <div className="text-xl font-bold">Test results</div>
                <div>{info.testResultIds.length} results</div>
              </div>

              {!test_results_id.length || (
                <div className="flex gap-4 aictr *:py-2 *:w-42">
                  <Button
                    className="bg-white text-[#ee202d]"
                    icon="file_export"
                    onClick={() => {
                      window.open(test_orders.getPDFDownloadLink(info.id), "_blank");
                    }}
                  >
                    Export PDF
                  </Button>
                </div>
              )}
            </div>
            <div className="flex-1"></div>
            <div className="w-120">
              <SearchInput />
            </div>
          </div>

          {testResults.map((test) => {
            const testType = test_orders.getTestCatalogue(test.testType);

            console.log(testType);

            return (
              <TestResultsDisplay
                results={test}
                name={testType?.fullName}
                description={testType?.description}
              />
            );
          })}
        </div>
      </div>
    </div>
  );
}
