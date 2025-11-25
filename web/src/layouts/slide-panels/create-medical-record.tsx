import SlidePanelHeader from "@components/slide-panels/sp-header";

import { Input } from "@components/shared/inputs";
import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import { useToaster } from "@components/toaster";
import { useRouteData } from "@utils/routes";
import { useSlidePanel } from "@utils/slide-panel";
import { useAppData } from "@services/data/context";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useMedicalRecordForm } from "../../hooks/forms/use-medical-record";
import { AsyncSelect } from "@components/custom/async-select";

export default function CreateMedicalRecordPanel(props: { patientCode?: string }) {
  const toaster = useToaster();
  const { patients } = useAppData();

  const route = useRouteData();
  const panel = useSlidePanel();

  const form = useMedicalRecordForm({
    defaultValues: {
      patientCode: props.patientCode ?? "",
      visitDate: "",
      diagnosis: "",
      clinicalNotes: "",
    },
    async handleSubmit(value) {
      try {
        await patients.createMedicalRecord(value);

        toaster.success("New medical record created successfully");

        route.loadData(true);
        panel.close();
      } catch (err) {
        const objErr = getResError(err);

        if (objErr) {
          form.setError(objErr);
        }

        const msgErr = parseErrorMessage(err);
        toaster.error(msgErr);
      }
    },
  });

  async function submit() {
    await form.submit();
  }

  const getPatients = () => patients.getAllPatients();

  return (
    <div className="w-full h-full">
      <SlidePanelHeader
        title="Add new medical record"
        description="Add a new medical record into the system"
        icon="medical_information"
      />

      <div className="**:[.field]:h-13 p-8 flex coll gap-4">
        <AsyncSelect
          {...form.register("patientCode")}
          label="Patient"
          fetcher={getPatients}
          mapItem={(item) => ({
            name: item.fullName,
            value: item.patientCode,
            sub: item.patientCode,
          })}
        />

        <Input
          {...form.register("visitDate")}
          label="Visit date"
          icon="calendar_month"
          type="datetime-local"
        />

        <Input
          {...form.register("clinicalNotes")}
          label="Clinical Notes"
          icon="note"
          style={{ gridColumn: "1 / -1" }}
        />

        <Input {...form.register("diagnosis")} label="Diagnosis" icon="diagnosis" />

        <div className="mt-8" style={{ gridColumn: "1 / -1" }}>
          <Button className="submit-button" onClick={submit} loading={form.loading}>
            <Icon name="send" />
            Submit Info
          </Button>
        </div>
      </div>
    </div>
  );
}
