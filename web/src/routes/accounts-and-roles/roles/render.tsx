import { SearchInput } from "@components/search";

import RoleItem from "@components/roles/role-item";
import RoleDetails from "@components/roles/role-details";

import { useRouteData } from "@utils/routes";

import type { T_RoleDetails } from "@services/data/iam/type";
import { useState } from "react";

export default function RolesRender() {
  const { data } = useRouteData<T_RoleDetails[]>();
  const [current, setCurrent] = useState("");

  function viewRoleDetails(roleCode: string) {
    return () => setCurrent(roleCode);
  }

  return (
    <div className="content-wrapper flex-row">
      <div className="h-full w-140 *:my-4 mx-6">
        <SearchInput placeholder={`Search in ${data.length} roles`} />

        {data.map((role) => {
          return (
            <RoleItem
              className={
                role.roleCode === current ? "bg-primary text-primary-content" : ""
              }
              onClick={viewRoleDetails(role.roleCode)}
              data={role}
            />
          );
        })}
      </div>

      <div className="flex-1 bg-base-300 my-4 mr-4 overflow-y-scroll rounded-box overflow-hidden">
        <RoleDetails data={data.find((r) => r.roleCode === current)} />
      </div>
    </div>
  );
}
