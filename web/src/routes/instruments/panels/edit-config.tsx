import SlidePanelHeader from "@components/slide-panels/sp-header";
import { Button } from "@components/shared/buttons";
import { Input } from "@components/shared/inputs";
import { useToaster } from "@components/toaster";

import { useAppData } from "@services/data/context";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useSlidePanel } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";

import { useConfigForm } from "../forms/config";
import type { T_InstrumentConfig } from "@services/data/warehouse/type";

export default function EditConfigPanel(props: { value: T_InstrumentConfig | null }) {
  const { warehouse } = useAppData();

  const toaster = useToaster();
  const panel = useSlidePanel();
  const route = useRouteData();

  const form = useConfigForm({
    defaultValue: {
      name: props.value?.name ?? "",
      description: props.value?.description ?? "",
      value: props.value?.value ?? "",
    },
    async handleSubmit(value) {
      if (!props.value) return;

      try {
        await warehouse.editConfig(props.value.id, value);
        toaster.success("Config info saved sucessfully");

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

  async function submit() {
    await form.submit();
  }

  return (
    <div className="w-full h-full">
      <SlidePanelHeader
        title="Edit Configuration"
        description="Edit configuration for instruments"
        icon="construction"
      />

      <div className="p-8 *:not-first:my-8">
        <div className="flex gap-8">
          <Input
            label="Configuration name"
            placeholder="Test Mode"
            className="flex-1"
            {...form.register("name")}
          />

          <Input label="Value" placeholder="Routine" {...form.register("value")} />
        </div>

        <Input
          label="Description"
          placeholder="Specifies whether the analyzer is operating in routine or STAT mode"
          {...form.register("description")}
        />

        <Button
          className="submit-button"
          loading={form.loading}
          onClick={submit}
          children="Send"
          icon="send"
        />
      </div>
    </div>
  );
}
