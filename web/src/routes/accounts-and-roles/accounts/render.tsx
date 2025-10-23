import UserInfoPanel from "@layouts/slide-panels/user-info";

import { SearchInput } from "@components/search";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import type { T_Page, T_RoleBasic, T_UserDetails } from "@services/data/iam/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel/context";
import { useRouteData } from "@utils/routes";
import { parsePhoneNum } from "@utils/parsers";

import { calculateAge, format } from "./utils";
import { useNavigate } from "react-router";

export default function AccountsRender() {
  // const alert = useAlertBanner();
  const navigate = useNavigate();
  const slideProps = useSlideProps();

  const data = useRouteData<T_Page<T_UserDetails>>();

  // useEffect(() => {
  //   const a = alert.show({ message: "Your data has been loaded!", type: "success" });
  //   return () => a.remove();
  // }, []);

  const filtered = data.data.content; /*.filter((item) => {
    const str = JSON.stringify(item).toLowerCase();
    return str.includes(query.toLowerCase());
  }); */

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
            <SearchInput className="max-w-160" onSubmit={reload} />
          </div>
        </div>

        <div>
          <div
            className="p-2 flex aictr gap-4 text-sm"
            style={{ opacity: data.state === "reloading" ? 1 : 0 }}
          >
            <span className="loading loading-sm"></span>
            Loading data from server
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
              render(item) {
                return <Role role={item.role} />;
              },
              width: "w-46",
              header: "Role",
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
              header: <div className="tactr">Gender</div>,
              render: (item) => (
                <div className="capitalize tactr">
                  {item.gender.toLowerCase() || "Unknown"}
                </div>
              ),
              width: "w-26",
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
          ]}
          rowProps={(item) => ({
            className: "py-2.5 aictr *:px-2 hover-wrapper select-text! gap-4",
            onDoubleClick: () => navigate(`/accounts/${item.id}`),
          })}
          headerClassName="bg-base-300/60 backdrop-blur-xl gap-4"
          footerClassName="border-t-1 border-base-content/10"
        />
      </div>

      <SlidePanelWrapper controller={slideProps}>
        <UserInfoPanel mode="create" />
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

function Role({ role }: { role?: T_RoleBasic }) {
  const DEFAULT = "var(--color-base-content)";

  const colors: Record<string, string | undefined> = {};

  return (
    <div
      className="capitalize whitespace-pre-line"
      style={{
        color: colors[role?.code ?? ""] ?? DEFAULT,
      }}
    >
      {role?.name.toLowerCase() ?? "Unassigned"}
    </div>
  );
}
