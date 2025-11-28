import { useState } from "react";

import SlidePanelHeader from "@components/slide-panels/sp-header";
import { AsyncSelect } from "@components/custom/async-select";
import { useToaster } from "@components/toaster";
import { Button } from "@components/shared/buttons";
import { Input } from "@components/shared/inputs";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useSlidePanel } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";

import { useAppData } from "@services/data/context";

import { useInstrumentForm } from "../forms/instruments";
import type { T_Instrument, T_InstrumentConfig } from "@services/data/warehouse/type";
import ReagentCard from "@components/custom/reagent-info-card";

import type { T_ReagentInfo } from "@services/data/reagents/type";
import ConfigCard from "@components/custom/config-info-card";

export default function EditInstrumentsPanel(props: { values: T_Instrument | null }) {
  const { warehouse, instrument } = useAppData();

  const panel = useSlidePanel();
  const toaster = useToaster();
  const route = useRouteData();

  const [reagents, setReagents] = useState<T_ReagentInfo[]>([]);
  const [configs, setConfigs] = useState<T_InstrumentConfig[]>([]);

  const form = useInstrumentForm({
    defaultValues: {
      reagentIds: props.values?.reagentIds[0] ?? "",
      configurations: props.values?.configurationIds[0] ?? "",
      name: props.values?.name ?? "",
      status: props.values?.status ?? "",
    },
    async handleSubmit(value) {
      if (!props.values) return;

      try {
        await warehouse.editInstrument(props.values.id, {
          ...value,
          reagentIds: [value.reagentIds] as any,
          configurations: [value.configurations] as any,
        });
        toaster.success("Edit instrument sucessfully");

        panel.close();
        route.loadData(true);
      } catch (err) {
        const msgErr = getResError(err);

        if (msgErr) {
          form.setError(msgErr);
        } else {
          toaster.error(parseErrorMessage(msgErr));
        }
      }
    },
  });

  const fetchReagents = async () => {
    const c = await instrument.getAllAgents();
    setReagents(c);

    return c;
  };
  const fetchConfigs = async () => {
    const c = await warehouse.getAllConfigs();
    setConfigs(c);

    return c;
  };

  return (
    <div className="w-full h-full overflow-y-scroll">
      <SlidePanelHeader
        title="Edit instrument"
        description="Edit system's instrument"
        icon="fax"
      />

      <div className="p-8 *:my-8 **:[.field]:h-14">
        <Input label="Instrument Name" className="flex-1" {...form.register("name")} />

        <AsyncSelect
          label="Reagent"
          fetcher={fetchReagents}
          mapItem={(i) => ({ name: i.name, value: i.id, sub: i.description })}
          {...form.register("reagentIds")}
        />

        <ReagentCard
          reagent={reagents.find((r) => r.id === form.register("reagentIds").value)}
        />

        <AsyncSelect
          label="Configuration"
          fetcher={fetchConfigs}
          mapItem={(i) => ({ name: i.name, value: i.id, sub: i.description })}
          {...form.register("configurations")}
        />

        <ConfigCard
          config={configs.find((r) => r.id === form.register("configurations").value)}
        />

        <div>
          <Button
            className="submit-button"
            loading={form.loading}
            onClick={form.submit}
            icon="send"
          >
            Submit
          </Button>
        </div>
      </div>
    </div>
  );
}
