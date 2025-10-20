import { useState } from "react";

import CreateUserPanel from "@layouts/slide-panels/create-user";

import { FilterButton, SearchInput } from "@components/search";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import type { T_Page, T_Role, T_UserDetails } from "@services/data/iam/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel/context";
import { useRouteData } from "@utils/routes";
import { parsePhoneNum } from "@utils/parsers";

import { calculateAge, format } from "./utils";

export default function AccountsRender() {
  // const alert = useAlertBanner();
  const slideProps = useSlideProps();

  const data = useRouteData<T_Page<T_UserDetails>>();

  const [query, setQuery] = useState("");
  function handleQuery(e: string) {
    setQuery(e);
  }

  // useEffect(() => {
  //   const a = alert.show({ message: "Your data has been loaded!", type: "success" });
  //   return () => a.remove();
  // }, []);

  const filtered = data.data.items.filter((item) => {
    const str = JSON.stringify(item).toLowerCase();
    return str.includes(query.toLowerCase());
  });

  function reload() {
    if (data.state === "reloading") return;
    data.reload(true);
    // toaster.success("Data synced with server!", 4000);
  }

  return (
    <div className="content-wrapper">
      <div className="p-4 mt-4 flex aictr gap-16 spbtw">
        <div className="flex gap-4 flex-1">
          <div className="flex-1">
            <SearchInput onValue={handleQuery} />
          </div>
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

        <div className="flex gap-2 *:py-3">
          <Button
            loading={data.state === "reloading"}
            className="btn-secondary"
            icon="refresh"
            onClick={reload}
          >
            Refresh
          </Button>
          <Button className="btn-primary" icon="add" onClick={slideProps.open}>
            New User
          </Button>
        </div>
      </div>

      <div className="flex-1 mx-4">
        <MyTable
          renderArr={[...filtered]}
          columns={[
            {
              header: "",
              render(item) {
                return (
                  !item.isLocked || (
                    <Icon
                      name="lock"
                      title={`This account is locked (${item.lastLoginFailAt})`}
                    />
                  )
                );
              },
              width: "w-5",
            },
            {
              render(item) {
                return <Role role={item.role} />;
              },
              width: "w-30",
              header: "Role",
            },
            {
              header: <div className="tactr">Gender</div>,
              render: (item) => (
                <div className="capitalize tactr">
                  {item.gender.toLowerCase() || "Unknown"}
                </div>
              ),
              width: "w-20",
            },
            {
              header: "Full Name",
              render: (item) => (
                <div className="capitalize">
                  <div className="text-[1.15em]">
                    {item.gender === "MALE" ? "Mr" : "Ms"}. {item.fullName}
                  </div>
                  <Identify number={item.identifyNumber} />
                </div>
              ),
              width: "auto",
            },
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
              header: <div className="tactr">Action</div>,
              width: "w-38",
              render() {
                return (
                  <div className="*:w-10! *:h-10! *:btn-soft flex aictr gap-2 show-on-hover">
                    <Button icon="edit" />
                    <Button icon="visibility" />
                    <Button icon="delete" className="btn-error" />
                  </div>
                );
              },
            },
          ]}
          rowProps={() => ({
            className: "py-2.5 aictr *:px-2 hover-wrapper select-text!",
          })}
          headerClassName="bg-base-300/60 backdrop-blur-xl *:px-2"
          footerClassName="border-t-1 border-base-content/10"
        />
      </div>

      <SlidePanelWrapper controller={slideProps}>
        <CreateUserPanel />
      </SlidePanelWrapper>
    </div>
  );
}

function Identify({ number }: { number: string }) {
  return (
    <div className="flex aiend gap-1">
      <Icon name="id_card" />
      {number.replace(/(.{3})/g, "$1 ")}
    </div>
  );
}

function Role({ role }: { role?: T_Role }) {
  const colors: Record<string, string | undefined> = {
    ADMIN: "var(--color-error)",
    "": "var(--color-base-content)",
  };

  return (
    <div
      className="flex aictr gap-1 capitalize whitespace-pre-line font-bold"
      style={{
        color: colors[role?.roleCode ?? ""],
      }}
    >
      {role?.roleName.toLowerCase() ?? "-"}
    </div>
  );
}
