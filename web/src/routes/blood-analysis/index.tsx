import LoadingPanel from "@layouts/single/loading-panel";

import { TabMenu } from "@components/shared/tabs";
import { AppHeader } from "@utils/header";

export default function BloodAnalysisRouteItem() {
  return (
    <div className="content-wrapper">
      <AppHeader title="Blood Analysis" description="System's blood analysis" icon="biotech" />

      <div className="flex jcctr p-8">
        <TabMenu tabs={["Option A", "Long Option B", "Very Long Option C", "D"]} />
      </div>

      <div className="flex-1">
        <LoadingPanel />
      </div>
    </div>
  );
}
