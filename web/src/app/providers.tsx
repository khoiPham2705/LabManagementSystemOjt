import { BrowserRouter } from "react-router";

import { AppDataProvider } from "@services/context";
import { DataProvider } from "@services/index";

import { AppHeaderProvider } from "@utils/header";
import { ToasterProvider } from "@components/toaster";

const labProvider = new DataProvider();

export default function AppProviderWrapper(props: React.PropsWithChildren) {
  return (
    <BrowserRouter>
      <AppHeaderProvider
        info={{
          title: "LA-B",
          description: "Laboratory Management System",
        }}
      >
        <AppDataProvider provider={labProvider}>
          <ToasterProvider>{props.children}</ToasterProvider>
        </AppDataProvider>
      </AppHeaderProvider>
    </BrowserRouter>
  );
}
