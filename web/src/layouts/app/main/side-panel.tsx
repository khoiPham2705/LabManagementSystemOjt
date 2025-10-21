import { useState } from "react";

import LoginCredentialExpiration from "@components/panels/side/credential-expiration";
import NavigationOptions from "@components/panels/side/navigate-options";
import UserInfoActions from "@components/panels/side/user-info-actions";
import SidebarLogos from "@components/panels/side/sidebar-logo";

import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

const items = [
  { icon: "experiment", name: "Laboratory", path: "/laboratory" },
  { icon: "medical_information", name: "Medical Records", path: "/medical_records" },
  { icon: "fax", name: "Instruments & Devices", path: "/instruments" },
  { icon: "lab_panel", name: "Reagents", path: "/reagents" },
  { icon: "user_attributes", name: "Accounts & Roles", path: "/accounts_and_roles" },
  { icon: "monitor_heart", name: "System Monitor", path: "/monitor" },
];

export default function SidePanel() {
  const [miniMode, setMiniMode] = useState(false);

  // function toggleMini() {
  //   setMiniMode((a) => !a);
  // }

  const clss = ["side-panel flex coll py-2 pl-4 bg-base-200"];
  if (miniMode) {
    clss.push("mini");
  }

  function toggleMini() {
    setMiniMode((c) => !c);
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

      <NavigationOptions options={items} />

      <div className="flex-1"></div>

      <UserInfoActions />

      <LoginCredentialExpiration />
    </div>
  );
}
