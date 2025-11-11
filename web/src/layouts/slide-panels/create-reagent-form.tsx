import SlidePanelHeader from "@components/slide-panels/sp-header";
import { AsyncSelect } from "@components/custom/async-select";
import { Button } from "@components/shared/buttons";
import { Input } from "@components/shared/inputs";
import { Icon } from "@components/icons/google";
import { useToaster } from "@components/toaster";

import { useReagents } from "@hooks/forms";

import { useAppData } from "@services/data/context";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useSlidePanel } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";

export default function CreateReagents() {
  const { instrument } = useAppData();

  const toaster = useToaster();
  const panel = useSlidePanel();
  const data = useRouteData();

  const form = useReagents({
    async handleSubmit(value) {
      try {
        await instrument.createReagent(value);

        toaster.success("Create reagent successfully!");
        panel.close();

        // Reloading panel (w/ reload tag)
        data.loadData(true);
      } catch (error: any) {
        const msgErr = getResError(error);

        if (msgErr) {
          form.setError(msgErr);
          return;
        }

        toaster.error(parseErrorMessage(error));
      }
    },
  });

  async function submitPressed() {
    // console.log("Submitting info . . .");
    await form.submit();
  }

  const vendorFetch = () => instrument.getAllVendors();
  const manusFetch = () => instrument.getAllManufacturers();
  const lotNumFetch = () => instrument.getAllLotNumbers();
  const catalogFetch = () => instrument.getAllCatalogs();

  return (
    <div className="w-full h-full **:[.field]:h-13">
      <SlidePanelHeader
        title="Create new reagents"
        description="Add a new reagent to the system"
        icon="lab_panel"
      />

      <div className="p-8 flex coll gap-6">
        <Input label="Name" {...form.register("name")} />
        <Input label="Description" {...form.register("description")} />
      </div>

      <div className="grid grid-cols-2 gap-x-8 gap-y-8 px-8">
        <AsyncSelect
          fetcher={catalogFetch}
          mapItem={(item) => {
            return {
              name: item.catalogNumber,
              value: item.id,
            };
          }}
          label="Catalog Number"
          {...form.register("catalogNumberId")}
        />

        <AsyncSelect
          fetcher={manusFetch}
          mapItem={(item) => {
            return {
              name: item.manufacturer,
              value: item.id,
            };
          }}
          label="Manufacturer"
          {...form.register("manufacturerId")}
        />

        <AsyncSelect
          fetcher={lotNumFetch}
          mapItem={(item) => {
            return {
              name: item.lotNumber,
              value: item.id,
            };
          }}
          label="Lot Number"
          {...form.register("lotNumberId")}
        />

        <AsyncSelect
          fetcher={vendorFetch}
          mapItem={(item) => {
            return {
              name: item.vendorName,
              value: item.id,
            };
          }}
          label="Vendor"
          {...form.register("vendorId")}
        />

        <Input label="Exiration Date" type="date" {...form.register("expirationDate")} />
      </div>

      <div className="mt-8 p-8" style={{ gridColumn: "1 / -1" }}>
        <Button className="submit-button" onClick={submitPressed} loading={form.loading}>
          <Icon name="send" />
          Submit Info
        </Button>
      </div>
    </div>
  );
}
