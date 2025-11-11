import { useState } from "react";

import { SearchInput } from "@components/custom";
import RoleItem from "@components/roles/role-item";
import RoleDetails from "@components/roles/role-details";

import { useRouteData } from "@utils/routes";

import type { T_RoleBasic } from "@services/data/iam/type";

export default function RolesRender() {
  const { data } = useRouteData<T_RoleBasic[]>();
  const [current, setCurrent] = useState("");

  function viewRoleDetails(id: string) {
    return () => setCurrent(id);
  }

  return (
    <div className="content-wrapper flex-row gap-4">
      <div className="h-full max-w-140 w-4/10 *:my-4 pl-4 pr-2 overflow-y-auto overflow-x-hidden">
        <SearchInput
          placeholder={`Search in ${data.length} roles`}
          className="sticky top-4 bg-base-100"
        />

        {data.map((role) => {
          return (
            <RoleItem
              active={role.id === current}
              onClick={viewRoleDetails(role.id)}
              data={role}
            />
          );
        })}
      </div>

      <div className="flex-1 bg-base-300 my-4 mr-4 overflow-y-auto rounded-box overflow-hidden">
        <RoleDetails data={data.find((r) => r.id === current)} />
      </div>
    </div>
  );
}
