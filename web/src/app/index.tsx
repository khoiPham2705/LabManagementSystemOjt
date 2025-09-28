import AuthorizationPanel from "@layouts/app/auth/AuthPanel";
import MainPanel from "@layouts/app/main/MainPanel";
import SidePanel from "@layouts/app/main/SidePanel";

import ApplicationRoutes from "@routes/index";

import { useAppData } from "@services/context";

function App() {
  const { auth } = useAppData();

  if (!auth.isAuthorized()) {
    return <AuthorizationPanel />;
  }

  return (
    <div className="flex w-full h-full">
      <SidePanel />
      <MainPanel>
        <ApplicationRoutes />
      </MainPanel>
    </div>
  );
}

export default App;
