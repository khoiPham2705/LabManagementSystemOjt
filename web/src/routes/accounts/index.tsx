import { format } from "date-fns";

import { MyTable } from "@components/shared/tables";

import { useAppData } from "@services/data/context";
import type { T_Page, T_UserDetails } from "@services/data/iam/type";

import { CustomRouteElement, useRouteData } from "@utils/routes";
import { AppHeader } from "@utils/header";
import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import useUserDialog from "@components/dialogs/CreateUserDialog";

export default function AccountsRouteItem() {
  const { auth } = useAppData();

  return (
    <CustomRouteElement
      element={<AccountsRender />}
      loader={auth.getAllUsers.bind(auth)}
    />
  );
}

const fm = (d: string) => format(d, "dd/MM/yyyy");

export const calculateAge = (dob: string) => {
  if (!dob) return null;
  const diffMs = Date.now() - new Date(dob).getTime();
  const ageDt = new Date(diffMs);
  return Math.abs(ageDt.getUTCFullYear() - 1970);
};

function AccountsRender() {
  const loaded = useRouteData<T_Page<T_UserDetails>>();
  const CreateUserForm = useUserDialog();

  return (
    <div className="content-wrapper">
      <AppHeader
        title="Accounts & Roles"
        description="System's registered accounts and roles"
        icon="user_attributes"
      />

      <div className="p-4 mt-4 flex jcend">
        <Button className="btn btn-soft btn-primary py-1" onClick={CreateUserForm.open}>
          <Icon name="add" />
          Create New User
        </Button>
      </div>

      <div className="flex-1 mx-4">
        <MyTable
          renderArr={[...loaded.data.items]}
          columns={[
            {
              header: "",
              render(item) {
                return (
                  !item.isLocked || (
                    <Icon
                      name="lock"
                      title={`This account is locked ${item.lastLoginFailAt}`}
                    />
                  )
                );
              },
              width: "w-4",
            },
            {
              header: "ID Number",
              render: (item) => {
                return item.identifyNumber;
              },
              width: "w-28",
            },
            { header: "Email Address", render: (item) => item["email"], width: "auto" },
            { header: "Full Name", render: (item) => item["fullName"], width: "auto" },
            {
              header: "Phone Number",
              render: (item) => "(+84)" + item.phoneNumber.slice(1),
              width: "w-34",
            },
            {
              header: "DoB",
              render: (item) => fm(item.dateOfBirth),
              width: "w-30",
            },
            {
              header: "Address",
              render: (item) => item.address,
              width: "auto",
            },
            {
              header: "Age",
              render: (item) => calculateAge(item.dateOfBirth),
              width: "w-12",
            },
            {
              header: "Gender",
              render: (item) => <span className="cap">{item.gender || "Unknown"}</span>,

              width: "w-24",
            },
          ]}
          rowClassName="py-2.5 gap-2"
          headerClassName="gap-2"
          footerClassName="border-t-1 border-base-content/10"
          onRowContextMenu={() => {}}
        />
      </div>

      {CreateUserForm.Component}
    </div>
  );
}
