import { useAppData } from "@services/data/context";

import { CustomRouteElement } from "@utils/routes";
import { AppHeader, useHeader } from "@utils/header";

import { InstrumentsRender, ConfigsRender } from "./render";

export default function InstrumentsRouteItem() {
  const header = useHeader();
  const { warehouse } = useAppData();

  const instrLoader = () => warehouse.getAllInstruments();

  const configsLoader = () => warehouse.getAllConfigs();

  const shouldRender = (c: string) => header.currentTab === c;

  return (
    <>
      <AppHeader
        title="Instruments"
        description="System's Instruments"
        icon="fax"
        tabs={["Instruments", "Configurations"]}
      />

      <CustomRouteElement
        loader={instrLoader}
        element={<InstrumentsRender />}
        render={shouldRender("Instruments")}
      />

      <CustomRouteElement
        loader={configsLoader}
        element={<ConfigsRender />}
        render={shouldRender("Configurations")}
      />
    </>
  );
}
