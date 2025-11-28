import { useEffect, useState } from "react";

import { Select } from "@components/shared/selects";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import { useSettings } from "@services/settings/context";
import type { I_Configuration } from "@services/settings/type";

import { AppHeader } from "@utils/header";

export default function SettingsSlidePanel() {
  const settings = useSettings();

  const list = settings.getAll();

  return (
    <div className="w-full">
      <AppHeader
        icon="settings"
        title="Settings & Preferences"
        description="Manage account details and application configuration"
      />

      <div className="py-4 *:my-2">
        {list.map((option) => (
          <ConfigDisplay {...option} key={option.name} />
        ))}
      </div>
    </div>
  );
}

type T_ConfigDisplay = { config: I_Configuration<string> };

function ConfigDisplay(props: T_ConfigDisplay) {
  const { config } = props;
  const options = config.getOptions();
  const defVal = config.getDefault();
  // const defOpt = options.find((o) => o.value === defVal);

  const icon = config.icon;

  // if (disabled) {
  //   clss.push("pointer-events-none brightness-40");
  // }
  const [local, setLocal] = useState(config.getValue());
  const isDefaultValue = local === defVal;

  useEffect(() => config.setValue(local), [local]);

  useEffect(() => {
    config.on("value", setLocal);

    return () => config.off("value", setLocal);
  }, []);

  function restoreToDef() {
    if (isDefaultValue) return;
    setLocal(defVal);
  }

  const clss = ["setting-option p-4 rounded-field flex gap-4 aictr"];

  return (
    <div className={clss.join(" ")}>
      <div className="mx-3 btn btn-lg btn-square pointer-events-none">
        {icon ? <Icon name={icon} className="text-3xl!" /> : ""}
      </div>
      <div className="flex-1">
        <div className="font-semibold">{config.name}</div>
        <div className="text-base-content/60">{config.description}</div>
        {/* <div className="text-sm text-base-content/60">Default: {defOpt?.name}</div> */}
      </div>

      <div className="flex aictr jcend gap-2 flex-1">
        <div className="tooltip tooltip-left" data-tip="Restore to default">
          {isDefaultValue ? (
            <div className="w-12"></div>
          ) : (
            <Button
              icon="refresh"
              className="w-12! h-12! btn-warning btn-soft -mt-2"
              onClick={restoreToDef}
            />
          )}
        </div>
        <div className="max-w-100 flex-1 **:[.field]:h-12">
          <Select options={options} disableSearch={options.length < 5} state={[local, setLocal]} />
        </div>
      </div>
    </div>
  );
}
