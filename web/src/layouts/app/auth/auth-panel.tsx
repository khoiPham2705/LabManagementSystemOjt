import { useEffect, useState } from "react";
import { Navigate, Route, Routes } from "react-router";

import LoginFormPanel from "@components/panels/auth/login-form";
import BrandingColumn from "@components/panels/auth/branding-column";
import ToggleTheme from "@components/panels/auth/theme-toggle";
import { useAlertBanner } from "@components/alert-banner/context";

import { useAppData } from "@services/data/context";
import type { T_ServiceStatus } from "@services/data/type";

export default function AuthorizationPanel() {
  return (
    <Routes>
      <Route path="/" element={<AuthPanel />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

function AuthPanel() {
  const abanner = useAlertBanner();
  const { auth } = useAppData();

  const [serviceStatus, setServiceStatus] = useState("UNKNOWN");

  function handleStatChange(v: T_ServiceStatus) {
    setServiceStatus(v);
  }

  useEffect(() => {
    const sub = auth.onStatusChange(handleStatChange);
    return () => sub.unsubscribe();
  }, []);

  useEffect(() => {
    if (serviceStatus !== "OFFLINE") {
      return;
    }

    const b = abanner.show({
      type: "error",
      message: "Connection Error: Cannot establish connection to the IAM service!",
      permanent: true,
    });

    return () => {
      b.remove();
    };
  }, [serviceStatus]);

  return (
    <div className="w-full h-full bg-base-200">
      <div
        className="flex h-full *:h-full *:flex *:aictr rounded-field overflow-hidden"
        style={{
          // backgroundImage: `url("${url}")`,
          backgroundSize: "contain",
          backgroundPositionX: "right",
        }}
      >
        <div className="flex-1 px-16 py-16 bg-base-100">
          <BrandingColumn />
        </div>
        <div className="flex-1 flex coll aictr jcctr gap-8 p-16">
          <LoginFormPanel />
          <ToggleTheme />
        </div>
      </div>
    </div>
  );
}
