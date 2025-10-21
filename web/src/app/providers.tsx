import { BrowserRouter } from "react-router";

import { ToasterProvider } from "@components/toaster";

import { AppSettingsProvider } from "@services/settings/context";
import { AppDataProvider } from "@services/data/context";
import { DataProvider } from "@services/data/index";

import { AppHeaderProvider } from "@utils/header";

import AppSettings from "./settings";
import { AlertBannerProvider } from "@components/alert-banner/context";

const labProvider = new DataProvider();

//? Consider moving this to a config file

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
          <AlertBannerProvider>
            <AppDataProvider provider={labProvider}>
              <ToasterProvider>{props.children}</ToasterProvider>
            </AppDataProvider>
          </AlertBannerProvider>
        </AppHeaderProvider>
      </AppSettingsProvider>
    </BrowserRouter>
  );
}
