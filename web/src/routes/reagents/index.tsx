import { useAppData } from "@services/data/context";
import { CustomRouteElement } from "@utils/routes";
import { ReagentsRender } from "./render";
import { AppHeader } from "@utils/header";

export default function ReagentsRouteItem() {
  const { instrument } = useAppData();

  async function loader() {
    return await instrument.getAllAgents();
  }

  return (
    <>
      <AppHeader
        title="Reagents"
        description="System's Recorded Reagents"
        icon="lab_panel"
      />

      <CustomRouteElement loader={loader} element={<ReagentsRender />} />
    </>
  );
}
