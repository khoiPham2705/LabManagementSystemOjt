import { useEffect, useState } from "react";

import SlidePanelHeader from "@components/slide-panels/sp-header";
import { Button } from "@components/shared/buttons";
import { Input } from "@components/shared/inputs";
import { useToaster } from "@components/toaster";
import { Icon } from "@components/icons/google";

import useCreateReagent from "@hooks/forms/use-create-reagents";

import { useAppData } from "@services/data/context";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useSlidePanel } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";

import type { T_VendorInfo } from "@services/data/reagents/type";
import { Select } from "@components/shared/selects";

export default function CreateReagents() {
  const { instrument } = useAppData();

  const toaster = useToaster();
  const panel = useSlidePanel();
  const data = useRouteData();

  const [vendors, setVendors] = useState<T_VendorInfo[]>([]);

  useEffect(() => {
    instrument.getAllVendors().then((res) => {
      setVendors(res);
    });

    return () => {};
  }, []);

  const form = useCreateReagent({
    async handleSubmit(value) {
      try {
        await instrument.createReagent(value);

        toaster.success("Create reagent successfully!");
        panel.close();

        // Reloading panel (w/ reload tag)
        data.reload(true);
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
        <Input
          label="Catalog Number"
          placeholder="CAT-0001"
          {...form.register("catalogNumber")}
        />

        <Input
          label="Manufacturer"
          placeholder="Roche"
          {...form.register("manufacturer")}
        />

        <Input
          label="Lot Number"
          placeholder="LOT-2025-01B"
          {...form.register("lotNumber")}
        />

        <Input label="Exiration Date" type="date" {...form.register("expirationDate")} />

        <Select
          {...form.register("vendorId")}
          label="Vendor"
          options={vendors.map((v) => ({ value: v.id, name: v.vendorName }))}
        />
      </div>

      <div className="mt-8 p-8" style={{ gridColumn: "1 / -1" }}>
        <Button
          className="btn-primary btn-soft py-4 w-full"
          onClick={submitPressed}
          loading={form.loading}
        >
          <Icon name="send" />
          Submit Info
        </Button>
      </div>
    </div>
  );
}
