import { useAppData } from "@services/data/context";

import { CustomRouteElement } from "@utils/routes";
import { AccountsRender } from "./render";
import { AppHeader } from "@utils/header";

export default function AccountsRouteItem() {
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
        loader={auth.getAllUsers.bind(auth)}
      />
    </>
  );
}
