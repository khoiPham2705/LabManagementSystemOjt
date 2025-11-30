import { useEffect, useRef, useState } from "react";

import TestOrderCard from "@components/custom/test-order-card";

import { AsyncSelect } from "@components/custom/async-select";
import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import { useQuery } from "@hooks/use-query";

import { filterByQueryDeep } from "@utils/filters";
import { AppHeader } from "@utils/header";

import { useAppData } from "@services/data/context";
import type { T_CatalogueDetails, T_TestOrderDetails } from "@services/data/test-orders/type";
import { useInstrumentSelect } from "@components/selects/instrument-select";
import { useReagentSelect } from "@components/selects/reagent-select";
import { Input } from "@components/shared/inputs";
import { useTestCatalogueSelect } from "@components/selects/test-catalogue-select";
import TestOrderSteps from "@components/custom/blood-analysis-steps";
import PatientCard from "@components/custom/patient-info-card";
import { parseErrorMessage } from "@utils/parsers";
import { format } from "@utils/date";
import { useToaster } from "@components/toaster";

export default function BloodAnalysisRouteItem() {
  const { test_orders } = useAppData();

  const [selected, setSelected] = useState<string>("");
  const [testOrder, setTestOrder] = useState<T_TestOrderDetails[] | null>(null);
  const { query, setQuery } = useQuery();

  useEffect(() => {
    const c = { valid: true };

    async function fetch() {
      const list = await test_orders.getAllTestOrders();
      if (c.valid) setTestOrder(list);
    }

    fetch();

    return () => {
      c.valid = false;
    };
  }, []);

  const render = filterByQueryDeep(testOrder ?? [], query);

  const current = testOrder?.find((o) => o.id === selected) ?? null;

  return (
    <div className="content-wrapper flex-row p-6 pb-2 gap-6">
      <AppHeader title="Blood Analysis" description="System's blood analysis" icon="biotech" />

      <div className="flex-1 overflow-y-auto overflow-x-hidden max-w-108 space-y-4">
        {current ? (
          <>
            <TestOrderCard order={current} />

            <Button
              className="h-14! btn-block btn-soft btn-error"
              icon="refresh"
              onClick={() => setSelected("")}
            >
              Change Test Order
            </Button>

            <TestOrderSteps showProgress={false} currentStep={-1} />
          </>
        ) : (
          <>
            <div className="input sticky top-0 z-2 bg-base-100 outline-0! w-full h-12">
              <Icon name="search" />
              <input
                onChange={(e) => setQuery(e.target.value)}
                className="p-2!"
                placeholder="Search for test order . . ."
                value={query}
              />
            </div>
            {testOrder ? (
              render.map((order) => {
                return <TestOrderCard order={order} onClick={setSelected} />;
              })
            ) : (
              <div className="h-32 flex aictr jcctr">
                <span className="loading loading-xl"></span>
              </div>
            )}
            <div className="h-16"></div>
          </>
        )}
      </div>

      <div className="flex-1 h-full *:h-full *:rounded-box">
        {current ? <BloodAnalysisPanel order={current} /> : <SelectATestOrder />}
      </div>
    </div>
  );
}

function SelectATestOrder() {
  return (
    <div className="border-1 border-base-content/35 grid place-content-center gap-8">
      <Icon name="gesture_select" size={30} />
      <div className="text-lg">Select a test order to begin</div>
    </div>
  );
}

function BloodAnalysisPanel({ order }: { order: T_TestOrderDetails }) {
  const { instrument } = useAppData();
  const toaster = useToaster();

  const outputRef = useRef<HTMLTextAreaElement>(null);

  const [value, setValue] = useState("");
  const [loading, setLoading] = useState(false);

  const TestCatalogue = useTestCatalogueSelect((test) => {
    return order.testTypes.includes(test.abbreviation);
  });

  const InstrumentSelect = useInstrumentSelect();
  const ReagentSelect = useReagentSelect();

  const instru = InstrumentSelect.Current;
  const reage = ReagentSelect.Current;
  const catalog = TestCatalogue.Current;

  function log(msg: string, type = "LOG") {
    const t = outputRef.current;
    if (!t) return;

    const L = `[${type.toUpperCase()}] ${msg}`;
    t.value += L + "\n";
    t.scrollTo({ top: 9e9 });
  }

  function clearLog() {
    const t = outputRef.current;
    if (t) t.value = "";
  }

  async function submit() {
    if (!instru) {
      return log("Please select an instrument", "warn");
    }

    if (!catalog) {
      return log("Please select a test catalogue", "warn");
    }

    if (!reage) {
      return log("Please select a reagent", "warn");
    }

    if (!value) {
      return log("Please enter a value", "warn");
    }

    try {
      log("Submiting analysis info . . .");
      setLoading(true);

      const p = {
        orderId: order.id,
        testType: catalog.abbreviation,
        value: value,
        instrumentId: instru.id,
        reagentId: reage.id,
        quantityUsed: "1",
        unitOfMeasureId: instru.id,
      };

      log(JSON.stringify(p, null, 4));

      const data = await instrument.submitAnalysis(p);

      log("Output recieved from server");

      log("--------------- START ---------------");
      log(JSON.stringify(data, null, 4));
      log("--------------- END ---------------");

      toaster.success("Result submit sucessfully!");
    } catch (err) {
      const msg = parseErrorMessage(err);

      toaster.error("An error has occured, please see the output for more info", 4000);
      log("--------------- START ---------------", "ERR");
      log(JSON.stringify(msg, null, 4), "ERR");
      log("--------------- END ---------------", "ERR");
    } finally {
      setLoading(false);
      log("Submission attempt done!");
    }
  }

  return (
    <div className="flex aictr gap-8 *:h-full bg-base-200 p-4">
      <div className="space-y-8 flex-5">
        <div className="pt-4">
          <div className="text-2xl font-bold">Submitting test results for: {order.orderCode}</div>
        </div>

        <div className="*:w-full **:[.inputb]:h-14">{TestCatalogue.Component}</div>

        <div className="*:w-full **:[.inputb]:h-14">{InstrumentSelect.Component}</div>

        <div className="*:w-full **:[.inputb]:h-14 flex-1">{ReagentSelect.Component}</div>

        <Input
          label={`Value (${catalog?.unitOfMeasure || "Unknown"})`}
          className="**:[.input]:h-13"
          type="number"
          onValue={setValue}
        />

        <Button className="submit-button p-4!" icon="send" onClick={submit} loading={loading}>
          Submit Test Results
        </Button>
      </div>

      <div className="flex coll flex-3">
        <div className="flex aictr spbtw py-2">
          <div className="opacity-65">Response output</div>
          <button className="btn btn-warning btn-sm" onClick={clearLog}>
            Clear Output
          </button>
        </div>
        <textarea
          className="textarea w-full flex-1 outline-0! font-mono resize-none"
          readOnly
          ref={outputRef}
        ></textarea>
      </div>
    </div>
  );
}
