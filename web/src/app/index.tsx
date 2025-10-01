import AuthorizationPanel from "@layouts/app/auth/AuthPanel";

import MainPanel from "@layouts/app/main/MainPanel";
import SidePanel from "@layouts/app/main/SidePanel";
import LoadingPanel from "@layouts/single/LoadingPanel";

import ApplicationRoutes from "@routes/index";

import { useAppData } from "@services/data/context";

function App() {
  const { auth } = useAppData();

  const state = auth.getAuthState();

  switch (state) {
    case "NO_AUTH":
    case "AUTH_EXPIRED":
      return <AuthorizationPanel />;

    case "SIGNED_IN":
      return (
        <div className="flex w-full h-full">
          <SidePanel />
          <MainPanel>
            <ApplicationRoutes />
          </MainPanel>
        </div>
      );

    default:
    case "INITIAL":
    case "SIGNING_IN":
      return <LoadingPanel showLogo children={null} />;
  }
}

export default App;
