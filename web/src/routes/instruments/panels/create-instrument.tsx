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

export default function CreateInstrumentsPanel() {
  const { warehouse, instrument } = useAppData();

  const panel = useSlidePanel();
  const toaster = useToaster();
  const route = useRouteData();

  const form = useInstrumentForm({
    async handleSubmit(value) {
      try {
        await warehouse.createInstrument({
          ...value,
          reagentIds: [value.reagentIds] as any,
          configurations: [value.configurations] as any,
        });
        toaster.success("New config created sucessfully");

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
        title="Add a new instrument"
        description="Add a new instrument to the system"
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
              { value: "Ready", sub: "Ready" },
              { value: "Inactive", sub: "Inactive" },
              { value: "Maintainance", sub: "Maintainance" },
              { value: "In-use", sub: "In-use" },
            ]}
            {...form.register("status")}
          />
        </div>

        <AsyncSelect
          label="Reagent"
          fetcher={fetchReagents}
          mapItem={(i) => ({ sub: i.name, value: i.id, sub: i.description })}
          {...form.register("reagentIds")}
        />

        <AsyncSelect
          label="Configuration"
          fetcher={fetchConfigs}
          mapItem={(i) => ({ sub: i.name, value: i.id, sub: i.description })}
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
