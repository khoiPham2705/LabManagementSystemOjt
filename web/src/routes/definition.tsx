import AccountsAndRolesRouteItem from "./accounts-and-roles";
import MedicalRecordRouteItem from "./medical-records";
import BloodAnalysisRouteItem from "./blood-analysis";
import AccountDetailsRouteItem from "./accounts";
import InstrumentsRouteItem from "./instruments";
import TestOrdersRouteItem from "./test-orders";
import PatientsRouteItem from "./patients";
import ReagentsRouteItem from "./reagents";
import MonitorRouteItem from "./monitor";

import { checkPrivileges, PrivilegeCode } from "@utils/privilege";
import SettingsRouteItem from "./settings";
import TestZonePage from "@layouts/tests";

type T_RouteDefinition = {
  privileges: PrivilegeCode[];
  base_path?: { icon: string; name: string; path: string };

  element: React.ReactNode;
  path: string;
};

export const RouteDefinition: Record<string, T_RouteDefinition> = {
  test_orders: {
    privileges: [PrivilegeCode.TESTORDER_VIEW],
    base_path: { icon: "experiment", name: "Test Orders", path: "/test_orders" },

    element: <TestOrdersRouteItem />,
    path: "/test_orders/*",
  },

  blood_analysis: {
    privileges: [PrivilegeCode.CREATE_BLOOD_ANALYSIS],
    element: <BloodAnalysisRouteItem />,
    path: "/analysis/*",

    base_path: {
      path: "/analysis",
      icon: "biotech",
      name: "Blood Analysis",
    },
  },

  medical_records: {
    privileges: [PrivilegeCode.VIEW_MEDICAL_RECORD],
    base_path: {
      icon: "patient_list",
      name: "Medical Records",
      path: "/medical_records",
    },
    element: <MedicalRecordRouteItem />,
    path: "/medical_records/*",
  },

  patients: {
    privileges: [PrivilegeCode.VIEW_PATIENT],
    base_path: { icon: "people", name: "Patients", path: "/patients" },

    element: <PatientsRouteItem />,
    path: "/patients/*",
  },

  reagents: {
    privileges: [PrivilegeCode.VIEW_REAGENT, PrivilegeCode.VIEW_REAGENT_SUPPLY],
    element: <ReagentsRouteItem />,
    path: "/reagents/*",
    base_path: { icon: "lab_panel", name: "Reagents", path: "/reagents" },
  },

  instruments: {
    privileges: [PrivilegeCode.VIEW_INSTRUMENT],
    element: <InstrumentsRouteItem />,
    path: "/instruments/*",
    base_path: { icon: "fax", name: "Instruments & Devices", path: "/instruments" },
  },

  monitor: {
    privileges: [PrivilegeCode.DISABLED],
    element: <MonitorRouteItem />,
    path: "/monitor/*",
  },

  accounts: {
    privileges: [PrivilegeCode.USER_VIEW],
    element: <AccountDetailsRouteItem />,
    path: "/accounts/*",
  },

  iam_service: {
    privileges: [PrivilegeCode.USER_VIEW],
    base_path: {
      path: "/iam_service",
      icon: "user_attributes",
      name: "Accounts & Roles",
    },

    element: <AccountsAndRolesRouteItem />,
    path: "/iam_service",
  },

  settings: {
    privileges: [],
    path: "/settings",
    element: <SettingsRouteItem />,
  },

  // dev_testing: {
  //   privileges: [],
  //   path: "/dev_testing/*",
  //   element: <TestZonePage />,

  //   base_path: {
  //     path: "/dev_testing",
  //     icon: "ろ",
  //     name: "Development Zone",
  //   },
  // },
};

export function getRoutesDefinition(inputPrivilege: string[]) {
  return Object.values(RouteDefinition).filter((route) => {
    return checkPrivileges(inputPrivilege, route.privileges);
  });
}
