import { useEffect, useState } from "react";

import LoginCredentialExpiration from "@components/panels/side/credential-expiration";
import NavigationOptions from "@components/panels/side/navigate-options";
import UserInfoActions from "@components/panels/side/user-info-actions";
import SidebarLogos from "@components/panels/side/sidebar-logo";

import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import { useAppData } from "@services/data/context";

import type { T_UserBasic } from "@services/data/iam/type";
import { getRoutesDefinition } from "@routes/definition";
import { useSettings } from "@services/settings/context";

export type T_RoutePath = {
  icon: string;
  name: string;
  path: string;

  subroutes?: T_RoutePath[];
  exact?: boolean;
};

export default function SidePanel() {
  const settings = useSettings();
  const barStyle = settings.get("sidebar_style");

  const [miniMode, setMiniMode] = useState<boolean>();
  const { auth } = useAppData();

  const updateOnValue = (v: string) => setMiniMode(v === "mini");

  useEffect(() => {
    barStyle.on("value", updateOnValue);

    return () => barStyle.off("value", updateOnValue);
  }, []);

  useEffect(() => {
    if (miniMode === undefined) return;
    barStyle.setValue(miniMode ? "mini" : "full");
  }, [miniMode]);

  const clss = ["side-panel flex coll py-2 pl-4 bg-base-200"];
  if (miniMode || miniMode === undefined) {
    clss.push("mini");
  }

  function toggleMini() {
    setMiniMode((c) => !c);
  }

  const codes = auth.user?.privilegeCodes ?? [];
  const options = [];

  for (const route of getRoutesDefinition(codes)) {
    if (!route.base_path) continue;
    options.push(route.base_path);
  }

  return (
    <div className={clss.join(" ")}>
      <div className="flex aictr spbtw">
        <SidebarLogos />
        <Button className="w-10! h-10! btn-soft mr-2!" onClick={toggleMini}>
          <Icon name="chevron_left" className={miniMode ? "-rotate-180" : ""} />
        </Button>
      </div>

      <div className="h-0.5 w-3/8 m-auto bg-base-content/10 mb-2"></div>
      <NavigationOptions options={options} level={0} />
      <div className="flex-1"></div>

      <UserInfoActions />

      <LoginCredentialExpiration />
    </div>
  );
}
