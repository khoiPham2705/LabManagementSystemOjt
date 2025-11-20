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

import type { T_MedicalRecord } from "@services/data/patients/type";
import { format } from "@utils/date";

export default function EditMedicalRecordPanel(props: { value: T_MedicalRecord | null }) {
  const toaster = useToaster();
  const { patients } = useAppData();

  const route = useRouteData();
  const panel = useSlidePanel();

  const form = useMedicalRecordForm({
    defaultValues: {
      patientCode: props.value?.patientCode || "",
      visitDate: format(props.value?.visitDate ?? "", "yyyy-MM-dd'T'hh:mm"),
      diagnosis: props.value?.diagnosis || "",
      clinicalNotes: props.value?.clinicalNotes || "",
    },
    async handleSubmit(value) {
      try {
        if (!props.value) return;
        await patients.editMedicalRecord(props.value.medicalRecordCode, value);

        toaster.success("Medical record saved successfully");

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
        title="Edit medical record"
        description="Edit an existing medical record"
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

        <div>
          <div className="mb-2">
            <span>Clinical notes</span>
          </div>
          <textarea
            className="textarea w-full h-30 bg-base-300"
            onChange={(e) => {
              const v = e.target.value;
              form.register("clinicalNotes").onValue(v);
            }}
          >
            {form.register("clinicalNotes").value}
          </textarea>
        </div>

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
