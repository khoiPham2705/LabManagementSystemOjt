import { AlertBannersDisplay } from "@components/alert-banner";
import AuthPanel from "@layouts/app/auth/auth-panel";

import MainPanel from "@layouts/app/main/main-panel";
import SidePanel from "@layouts/app/main/side-panel";
import LoadingPanel from "@layouts/single/loading-panel";

import ApplicationRoutes from "@routes/index";

import { useAppData } from "@services/data/context";
import { useSettings } from "@services/settings/context";
import { importFont } from "@utils/fonts";
import { useEffect } from "react";

export function AppWrapper() {
  const settings = useSettings();

  function handleThemeChange(value: string) {
    document.documentElement.setAttribute("data-theme", value);
  }

  function handleFontChange(value: string) {
    if (!value.startsWith("var")) {
      importFont(value);
    }

    document.body.style.fontFamily = value;
  }

  function handleFontSize(value: string) {
    document.documentElement.style.fontSize = value;
  }

  function handleZoomChange(value: string) {
    document.body.style.zoom = value;
  }

  useEffect(() => {
    const theme = settings.get("app_theme");
    const font = settings.get("font_family");
    const size = settings.get("font_size");
    const zoom = settings.get("app_scaling");

    theme?.on("value", handleThemeChange);
    font?.on("value", handleFontChange);
    size?.on("value", handleFontSize);
    zoom?.on("value", handleZoomChange);

    const configs = settings.getAll();

    for (const config of configs) {
      const oldVal = localStorage.getItem(config.name);
      if (!oldVal) continue;

      settings.configs[config.name].setValue(oldVal);
    }

    settings.emitter.addListener("change", (name) => {
      const config = settings.configs[name];
      localStorage.setItem(name, config.getValue());
    });

    return () => {
      theme?.off("value", handleThemeChange);
      font?.off("value", handleFontChange);
      size?.off("value", handleFontSize);

      settings.emitter.removeAllListeners();
    };
  }, [settings]);

  return (
    <div className="flex h-full coll">
      <App />
      <AlertBannersDisplay />
    </div>
  );
}

function App() {
  const { auth } = useAppData();

  const state = auth.getAuthState();

  switch (state) {
    case "NO_AUTH":
    case "AUTH_EXPIRED":
      return <AuthPanel />;

    case "SIGNED_IN":
      return (
        <div className="flex flex-1">
          <SidePanel />
          <MainPanel>
            <ApplicationRoutes />
          </MainPanel>
        </div>
      );

    default:
    case "INITIAL":
    case "SIGNING_IN":
      return <LoadingPanel showLogo children={null} />;
  }
}
