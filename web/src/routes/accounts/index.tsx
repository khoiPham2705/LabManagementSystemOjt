import { Navigate, Route, Routes, useParams } from "react-router";

import { CustomRouteElement } from "@utils/routes";
import { AppHeader } from "@utils/header";

import AccountInfoDetails from "./details";
import { useAppData } from "@services/data/context";

export default function AccountDetailsRouteItem() {
  return (
    <Routes>
      <Route path="/:id" element={<AccountDetails />} />
      <Route path="*" element={<Redirect />} />
    </Routes>
  );
}

function AccountDetails() {
  const { auth } = useAppData();
  const { id = "" } = useParams();

  return (
    <>
      <AppHeader
        title="Account Details"
        description="Account detailed information"
        icon="person_book"
        tabs={["Basic Information", "Audit Logs"]}
      />
      <CustomRouteElement
        element={<AccountInfoDetails />}
        loader={() => {
          return auth.getUser(id);
        }}
      />
    </>
  );
}

function Redirect() {
  return <Navigate to={"/accounts_and_roles"} replace />;
}
