import SlidePanelHeader from "@components/slide-panels/sp-header";

import { AsyncSelect } from "@components/custom/async-select";
import { useToaster } from "@components/toaster";
import { Button } from "@components/shared/buttons";
import { Select } from "@components/shared/selects";
import { Input } from "@components/shared/inputs";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useSlidePanel } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";

import { useAppData } from "@services/data/context";

import { useInstrumentForm } from "../forms/instruments";
import type { T_Instrument } from "@services/data/warehouse/type";

export default function EditInstrumentsPanel(props: { values: T_Instrument | null }) {
  const { warehouse, instrument } = useAppData();

  const panel = useSlidePanel();
  const toaster = useToaster();
  const route = useRouteData();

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

  const fetchReagents = () => instrument.getAllAgents();
  const fetchConfigs = () => warehouse.getAllConfigs();

  return (
    <div className="w-full h-full">
      <SlidePanelHeader
        title="Edit instrument"
        description="Edit system's instrument"
        icon="fax"
      />

      <div className="p-8 *:my-8 **:[.field]:h-14">
        <div className="flex aicrtr gap-4">
          <Input label="Instrument Name" className="flex-1" {...form.register("name")} />
          <Select
            label="Status"
            className="w-64!"
            disableSearch
            options={[
              { value: "Ready", name: "Ready" },
              { value: "Inactive", name: "Inactive" },
              { value: "Maintainance", name: "Maintainance" },
              { value: "In-use", name: "In-use" },
            ]}
            {...form.register("status")}
          />
        </div>

        <AsyncSelect
          label="Reagent"
          fetcher={fetchReagents}
          mapItem={(i) => ({ name: i.name, value: i.id, sub: i.description })}
          {...form.register("reagentIds")}
        />

        <AsyncSelect
          label="Configuration"
          fetcher={fetchConfigs}
          mapItem={(i) => ({ name: i.name, value: i.id, sub: i.description })}
          {...form.register("configurations")}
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
