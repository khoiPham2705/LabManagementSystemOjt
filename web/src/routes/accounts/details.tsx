import { TableInfoDisplay } from "@components/shared/table-info";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import EditUserForm from "@layouts/slide-panels/edit-user-form";

import type { T_UserDetails } from "@services/data/iam/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel";
import { useRouteData } from "@utils/routes";
import { format } from "@utils/date";

export default function AccountInfoDetails() {
  const slideProps = useSlideProps();
  const data = useRouteData<T_UserDetails>();
  const info = data.data;

  function toggleEdit() {
    slideProps.toggle();
  }

  return (
    <div className="content-wrapper flex-row py-8 overflow-y-auto">
      <div className="w-3/11 max-w-100 px-8 sticky top-0">
        <div className="aspect-square bg-base-300 rounded-box flex aictr jcctr shadow-md">
          <Icon name="person" size="4rem" />
        </div>

        <div className="*:w-full *:h-14 *:my-2 *:btn *:btn-soft mt-2">
          <Button icon="edit" onClick={toggleEdit}>
            Edit Info
          </Button>
          <Button className="btn-error" icon="person_remove" disabled>
            Remove User
          </Button>
        </div>
      </div>

      <div className="flex-1 pr-4">
        <div className="flex coll gap-2 p-6 rounded-box bg-base-300 shadow-md">
          <div className="text-base-content/60">Account Details</div>
          <div className="text-3xl font-semibold">{info.fullName}</div>
          <div className="text-md">{info.email}</div>
        </div>

        <div className="h-1 w-32 mx-auto my-4 bg-base-content/60 rounded-full"></div>

        <TableInfoDisplay
          rows={[
            { icon: "shield", name: "Role", value: info.role?.name ?? "" },
            { icon: "transgender", name: "Gender", value: info.gender.toLowerCase() },
            { icon: "email", name: "Email", value: info.email },
            { icon: "home", name: "Home Address", value: info.address },
            { icon: "phone", name: "Phone Number", value: info.phoneNumber },
            {
              icon: "id_card",
              name: "Identify Number",
              value: info?.identifyNumber.replace(/(.{3})/g, "$1 "),
            },
            {
              icon: "login",
              name: "Last login at",
              value: format(info.lastLoginAt),
            },
          ]}
        />
      </div>

      <SlidePanelWrapper controller={slideProps}>
        <EditUserForm info={info} />
      </SlidePanelWrapper>
    </div>
  );
}
