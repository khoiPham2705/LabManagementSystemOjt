import { useAppData } from "@services/data/context";

import { CustomRouteElement } from "@utils/routes";
import { AppHeader, useHeader } from "@utils/header";

import AccountsRender from "./accounts/render";
import RolesRender from "./roles/render";

export default function AccountsRouteItem() {
  const header = useHeader();
  const { auth } = useAppData();

  return (
    <>
      <AppHeader
        title="Accounts & Roles"
        description="System's registered accounts and roles"
        icon="user_attributes"
        tabs={["Accounts", "Roles"]}
      />
      <CustomRouteElement
        element={<AccountsRender />}
        loader={({ location }) => {
          const search = new URLSearchParams(location.search);
          const query = search.get("query") ?? "";
          return auth.getAllUsers({ query });
        }}
        render={header.currentTab === "Accounts"}
      />
      <CustomRouteElement
        element={<RolesRender />}
        loader={auth.getAllRoles.bind(auth)}
        render={header.currentTab === "Roles"}
      />
    </>
  );
}
