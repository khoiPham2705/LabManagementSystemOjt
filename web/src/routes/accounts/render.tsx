import { useRouteData } from "@utils/routes";

import CreateUserPanel from "@layouts/slide-panels/CreateUserPanel";

import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";
import { MyTable } from "@components/shared/tables";

import type { T_Page, T_UserDetails } from "@services/data/iam/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel/context";

import { calculateAge, format } from "./utils";

export function AccountsRender() {
  const slideProps = useSlideProps();

  const loaded = useRouteData<T_Page<T_UserDetails>>();

  return (
    <div className="content-wrapper">
      <div className="p-4 mt-4 flex aiend spbtw">
        <div>
          {loaded.state !== "reloading" || (
            <div className="p-2 flex aictr gap-4 text-sm">
              <span className="loading loading-sm"></span>
              Syncing data with server . . .
            </div>
          )}
        </div>
        <Button className="btn btn-primary py-2" icon="add" onClick={slideProps.open}>
          New User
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
            { header: "Full Name", render: (item) => item["fullName"], width: "auto" },
            { header: "Email Address", render: (item) => item["email"], width: "auto" },
            {
              header: "Phone Number",
              render: (item) => "(+84)" + item.phoneNumber.slice(1),
              width: "w-34",
            },
            {
              header: "DoB",
              render: (item) => format(item.dateOfBirth),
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
              render: (item) => (
                <span className="capitalize">
                  {item.gender.toLowerCase() || "Unknown"}
                </span>
              ),

              width: "w-24",
            },
          ]}
          rowClassName="py-2.5 gap-4"
          headerClassName="gap-4 bg-primary/20"
          footerClassName="border-t-1 border-base-content/10"
          onRowContextMenu={() => {}}
        />
      </div>

      <SlidePanelWrapper controller={slideProps}>
        <CreateUserPanel />
      </SlidePanelWrapper>
    </div>
  );
}
