import { useEffect, useState } from "react";
import { format } from "date-fns";

import SlidePanelHeader from "@components/slide-panels/sp-header";

import { useToaster } from "@components/toaster";
import { Select } from "@components/shared/selects";
import { Button } from "@components/shared/buttons";
import { Input } from "@components/shared/inputs";
import { Icon } from "@components/icons/google";

import { useAppData } from "@services/data/context";
import type { T_RoleBasic, T_UserDetails } from "@services/data/iam/type";

import { useEditUserForm } from "@hooks/forms";

import { getResError, parseErrorMessage } from "@utils/parsers";
import { useSlidePanel } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";

export default function EditUserForm(props: { info: T_UserDetails }) {
  const { info } = props;

  const { auth } = useAppData();
  const toaster = useToaster();
  const panel = useSlidePanel();
  const data = useRouteData();

  const [roles, setRoles] = useState<T_RoleBasic[]>([]);

  const form = useEditUserForm({
    values: {
      fullName: info.fullName,
      gender: info.gender,
      identifyNumber: info.identifyNumber,
      phoneNumber: info.phoneNumber,
      address: info.address,
      email: info.email,
      id: info.id,

      roleId: info.role?.id ?? "",
      dateOfBirth: format(info.dateOfBirth, "yyyy-MM-dd"),
    },
    async handleSubmit(value) {
      try {
        await auth.editUser(value);

        toaster.success(`User edit successfully!`);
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

  useEffect(() => {
    auth.getAllRoles().then((roles) => {
      setRoles(roles);
    });

    return () => {};
  }, []);

  async function submitPressed() {
    // console.log("Submitting info . . .");
    await form.submit();
  }

  return (
    <div className="w-full h-full flex coll *:not-first:py-12">
      <SlidePanelHeader
        icon="person"
        title="Edit user"
        description="Edit user in the system"
      />

      <div className="grid grid-cols-2 gap-x-8 gap-y-4 **:[.field]:h-13 px-8">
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
            { value: "MALE", name: "Male" },
            { value: "FEMALE", name: "Female" },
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
          {...form.register("phoneNumber")}
          label="Phone Number"
          placeholder="0556 541 221"
          icon="phone"
        />

        <Input
          {...form.register("identifyNumber")}
          label="Identify Number"
          placeholder="055653121144"
          icon="id_card"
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

        <Select
          {...form.register("roleId")}
          label="User Role"
          options={roles.map((r) => ({ value: r.id, name: r.name }))}
        />

        <div className="mt-8" style={{ gridColumn: "1 / -1" }}>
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
    </div>
  );
}
