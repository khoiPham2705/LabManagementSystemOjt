import SlidePanelHeader from "@components/slide-panels/sp-header";

import { usePatientForm } from "../forms/patients";

import { Input } from "@components/shared/inputs";
import { Select } from "@components/shared/selects";
import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import { useToaster } from "@components/toaster";
import { useRouteData } from "@utils/routes";
import { useSlidePanel } from "@utils/slide-panel";
import { useAppData } from "@services/data/context";

import { getResError, parseErrorMessage } from "@utils/parsers";
import type { T_PatientDetails } from "@services/data/patients/type";

export default function EditPatientPanel(props: { value: T_PatientDetails | null }) {
  const toaster = useToaster();
  const { patients } = useAppData();

  const route = useRouteData();
  const panel = useSlidePanel();

  const form = usePatientForm({
    defaultValues: {
      fullName: props.value?.fullName ?? "",
      dateOfBirth: props.value?.dateOfBirth ?? "",
      gender: props.value?.gender ?? "",
      email: props.value?.email ?? "",
      phone: props.value?.phone ?? "",
      address: props.value?.address ?? "",
    },
    async handleSubmit(_value) {
      try {
        if (!props.value) return;

        await patients.editPatient(props.value.patientId, _value);

        toaster.success("Patient info saved successfully");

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

  return (
    <div className="w-full h-full">
      <SlidePanelHeader
        title="Edit patient information"
        description="Edit a patient details information"
        icon="person_edit"
      />

      <div className="grid grid-cols-2 gap-x-8 gap-y-4 **:[.field]:h-13 p-8">
        <Input
          {...form.register("fullName")}
          label="Full name"
          placeholder="Michael R. Jackson"
          icon="person"
        />

        <Select
          {...form.register("gender")}
          label="Gender"
          options={[
            { value: "Male", name: "Male" },
            { value: "Female", name: "Female" },
          ]}
          disableSearch
        />

        <Input
          {...form.register("address")}
          label="Home Address"
          placeholder="125 Address Way, Town Name, City Name, Country Name."
          icon="location_on"
          style={{ gridColumn: "1 / -1" }}
        />

        <Input
          {...form.register("phone")}
          label="Phone Number"
          placeholder="0556 541 221"
          icon="phone"
        />

        <Input
          {...form.register("dateOfBirth")}
          label="Date of Birth (mm/dd/yyyy)"
          type="date"
        />

        <Input
          {...form.register("email")}
          label="Email Address"
          placeholder="mrjackson@example.com"
          icon="email"
        />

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
