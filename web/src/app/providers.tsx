import { BrowserRouter } from "react-router";

import { ToasterProvider } from "@components/toaster";

import { AppSettingsProvider } from "@services/settings/context";
import { AppDataProvider } from "@services/data/context";
import { DataProvider } from "@services/data/index";

import { AppHeaderProvider } from "@utils/header";

import AppSettings from "./settings";

const labProvider = new DataProvider();

//? Consider moving/importing instead of const

const AppHeader = {
  title: "LA-B",
  description: "Laboratory Management System",
};

//? ( == ~~ == ; ) ...

export default function AppProviderWrapper(props: React.PropsWithChildren) {
  return (
    <BrowserRouter>
      <AppSettingsProvider settings={AppSettings}>
        <AppHeaderProvider info={AppHeader}>
          <AppDataProvider provider={labProvider}>
            <ToasterProvider>{props.children}</ToasterProvider>
          </AppDataProvider>
        </AppHeaderProvider>
      </AppSettingsProvider>
    </BrowserRouter>
  );
}
