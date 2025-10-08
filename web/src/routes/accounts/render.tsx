import CreateUserPanel from "@layouts/slide-panels/create-user";

import { FilterButton, SearchInput } from "@components/search";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import type { T_Page, T_UserDetails } from "@services/data/iam/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel/context";
import { useRouteData } from "@utils/routes";
import { parsePhoneNum } from "@utils/parsers";

import { calculateAge, format } from "./utils";

export function AccountsRender() {
  const slideProps = useSlideProps();

  const data = useRouteData<T_Page<T_UserDetails>>();

  return (
    <div className="content-wrapper">
      <div className="p-4 mt-4 flex aictr gap-16 spbtw">
        <div className="flex gap-4 flex-1">
          <SearchInput />
          <FilterButton />
        </div>
        <div>
          <div
            className="p-2 flex aictr gap-4 text-sm"
            style={{
              opacity: data.state === "reloading" ? 1 : 0,
            }}
          >
            <span className="loading loading-sm"></span>
            Syncing data with server . . .
          </div>
        </div>
        <Button className="btn btn-primary py-2" icon="add" onClick={slideProps.open}>
          New User
        </Button>
      </div>

      <div className="flex-1 mx-4">
        <MyTable
          renderArr={[...data.data.items]}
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
              width: "24px",
            },
            {
              header: "ID Number",
              render: (item) => {
                return item.identifyNumber;
              },
              width: "w-32",
            },
            { header: "Full Name", render: (item) => item["fullName"], width: "30%" },
            {
              header: "Contact info",
              render: (item) => {
                const num = parsePhoneNum(item.phoneNumber);

                return (
                  <div className="*:flex *:gap-2 *:aictr *:my-1">
                    <div>
                      <Icon name="phone" fill />
                      (+{num.code}) {num.number}
                    </div>
                    <div>
                      <Icon name="email" fill />

                      {item.email}
                    </div>
                  </div>
                );
              },
              width: "auto",
            },
            {
              header: "Date of birth",
              render: (item) => (
                <div className="flex gap-4">
                  <div>
                    {format(item.dateOfBirth)}
                    <div className="opacity-60">
                      Age: {calculateAge(item.dateOfBirth)}
                    </div>
                  </div>
                </div>
              ),
              width: "w-40",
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
          rowClassName="py-2.5 gap-4 aictr"
          headerClassName="gap-4 bg-primary/20 backdrop-blur-xl"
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
