import { AppHeader } from "@utils/header";
import { CustomRouteElement } from "@utils/routes";
import { OverviewPanel } from "./overview";

export default function MonitorRouteItem() {
  return (
    <>
      <AppHeader
        title="System Monitor"
        description="System's status and logging"
        icon="monitor_heart"
      />
      <CustomRouteElement element={<OverviewPanel />} />
    </>
  );
}
