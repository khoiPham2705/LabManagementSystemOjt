import { useNavigate } from "react-router";

import { SearchInput } from "@components/custom";
import { MyTable } from "@components/shared/tables";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import type { T_Page, T_RoleBasic, T_UserDetails } from "@services/data/iam/type";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel/context";
import { useRouteData } from "@utils/routes";
import { parsePhoneNum } from "@utils/parsers";

import { calculateAge, format } from "@utils/date";

import CreateUserForm from "@layouts/slide-panels/create-user-form";
import { useQuery } from "@hooks/use-query";
import { filterByQueryDeep } from "@utils/filters";

export default function AccountsRender() {
  const navigate = useNavigate();
  const slideProps = useSlideProps();

  const data = useRouteData<T_Page<T_UserDetails>>();
  const { debouncedQuery, setQuery, delaying, query } = useQuery(300);

  function reload() {
    if (data.state === "reloading") return;
    data.loadData(true);
    // toaster.success("Data synced with server!", 4000);
  }

  const searching = delaying && query.length > 0;
  const showLoading = data.state === "reloading" || searching;

  const filtered = filterByQueryDeep(
    data.data.content ?? [],
    searching ? debouncedQuery : query
  );

  return (
    <div className="content-wrapper">
      <div className="p-4 my-2 flex aictr gap-16 spbtw">
        <div className="flex gap-4 flex-1">
          <div className="flex-1">
            <SearchInput className="max-w-160" onValue={setQuery} />
          </div>
        </div>

        <div>
          <div
            className="p-2 flex aictr gap-4 text-sm"
            style={{ opacity: showLoading ? 1 : 0 }}
          >
            <span className="loading loading-sm"></span>
            Loading data from server
          </div>
        </div>

        <div className="flex gap-2 *:py-3">
          <Button loading={showLoading} icon="refresh" onClick={reload}>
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
              header: "Contact info",
              render: (item) => {
                const num = parsePhoneNum(item.phoneNumber);

                return (
                  <div className="info-line-block">
                    <div>
                      <span>
                        <Icon name="phone" fill />
                        Phone
                      </span>
                      (+{num.code}) {num.number}
                    </div>
                    <div>
                      <span>
                        <Icon name="email" fill />
                        Email
                      </span>

                      {item.email}
                    </div>
                  </div>
                );
              },
              width: "auto",
            },
            {
              header: "Date of birth",
              width: "w-40",
              render: (item) => (
                <div className="flex gap-4">
                  <div>
                    {format(item.dateOfBirth, "MM/dd/yyyy")}
                    <div className="opacity-60">
                      Age: {calculateAge(item.dateOfBirth)}
                    </div>
                  </div>
                </div>
              ),
            },
          ]}
          rowProps={(item) => ({
            className: "py-4 aictr hover-wrapper select-text! gap-4 px-4",
            onDoubleClick: () => navigate(`/accounts/${item.id}`),
          })}
          headerClassName="bg-base-300/60 backdrop-blur-xl gap-4 py-4 px-4"
          footerClassName="border-t-1 border-base-content/10"
        />
      </div>

      <SlidePanelWrapper controller={slideProps}>
        <CreateUserForm />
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
