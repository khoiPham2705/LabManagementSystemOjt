import NavigationOptions from "@components/panels/side/NavigationOptions";
import UserInfoActions from "@components/panels/side/UserInfoAction";
import SidebarLogos from "@components/panels/side/SidebarLogos";
import { useState } from "react";
import LoginCredentialExpiration from "@components/panels/side/LoginCredentialExpiration";

const items = [
  { icon: "experiment", name: "Laboratory", path: "/laboratory" },
  { icon: "medical_information", name: "Medical Records", path: "/medical_records" },
  { icon: "fax", name: "Instruments & Devices", path: "/instruments" },
  { icon: "lab_panel", name: "Reagents", path: "/reagents" },
  { icon: "user_attributes", name: "Accounts & Roles", path: "/accounts" },
  { icon: "dns", name: "System Monitor", path: "/monitor" },
];

export default function SidePanel() {
  const [miniMode, setMiniMode] = useState(false);

  function toggleMini() {
    setMiniMode((a) => !a);
  }

  const clss = ["side-panel flex coll py-2 pl-4"];
  if (miniMode) {
    clss.push("mini");
  }

  return (
    <div className={clss.join(" ")} onDoubleClickCapture={toggleMini}>
      <SidebarLogos />

      <div className="h-0.5 w-3/8 m-auto bg-base-content/10 mb-2"></div>

      <NavigationOptions options={items} />

      <div className="flex-1"></div>

      <UserInfoActions />

      <LoginCredentialExpiration />
    </div>
  );
}
