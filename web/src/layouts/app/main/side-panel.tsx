import { useState } from "react";

import LoginCredentialExpiration from "@components/panels/side/credential-expiration";
import NavigationOptions from "@components/panels/side/navigate-options";
import UserInfoActions from "@components/panels/side/user-info-actions";
import SidebarLogos from "@components/panels/side/sidebar-logo";

import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import { useAppData } from "@services/data/context";

import type { T_UserBasic } from "@services/data/iam/type";

export type T_RoutePath = {
  icon: string;
  name: string;
  path: string;
  roles: string[];

  subroutes?: T_RoutePath[];
  exact?: boolean;
};

const items: T_RoutePath[] = [
  {
    icon: "experiment",
    name: "Test Orders",
    path: "/test_orders",
    roles: ["ADMIN", "LAB_MANAGER"],
  },
  {
    icon: "lab_research",
    name: "Test Results",
    path: "/test_results",
    roles: ["CUSTOM_ROLE"],
  },
  {
    icon: "people",
    name: "Patients",
    path: "/patients",
    roles: ["ADMIN", "LAB_MANAGER"],

    subroutes: [
      {
        icon: "patient_list",
        name: "Medical Records",
        path: "/medical-records",
        roles: ["ADMIN", "LAB_MANAGER"],
      },
    ],
  },
  {
    icon: "fax",
    name: "Instruments & Devices",
    path: "/instruments",
    roles: ["ADMIN", "LAB_MANAGER"],
  },
  {
    icon: "lab_panel",
    name: "Reagents",
    path: "/reagents",
    roles: ["ADMIN", "LAB_MANAGER"],
  },
  {
    icon: "user_attributes",
    name: "Accounts & Roles",
    path: "/accounts_and_roles",
    roles: ["ADMIN"],
  },
  {
    icon: "monitor_heart",
    name: "System Monitor",
    path: "/monitor",
    roles: [],
  },
];

export default function SidePanel() {
  const [miniMode, setMiniMode] = useState(false);
  const { auth } = useAppData();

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

      <NavigationOptions options={items.filter((i) => filterTabs(auth.user, i.roles))} />

      <div className="flex-1"></div>

      <UserInfoActions />

      <LoginCredentialExpiration />
    </div>
  );
}

function filterTabs(user: T_UserBasic | null, roles: string[]) {
  if (!user) {
    return false;
  }

  const role = user.role?.code || "";
  return roles.includes(role);
}
