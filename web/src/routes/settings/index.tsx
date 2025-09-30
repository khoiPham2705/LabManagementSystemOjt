import { Icon } from "@components/icons/google";
import { SelectOptions } from "@components/shared/selects";

import { useSettings } from "@services/settings/context";
import type { I_Configuration } from "@services/settings/type";

import { AppHeader } from "@utils/header";

export default function SettingsRouteItem() {
  const settings = useSettings();

  const list = settings.getAll();

  return (
    <div className="content-wrapper">
      <AppHeader
        title="Settings & Preferences"
        description="Manage account details & configure application behavior"
        icon="Settings"
      />

      <div className="py-8 px-4 *:my-2">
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

  const clss = ["setting-option p-4 rounded-field flex gap-4 aictr"];

  // if (disabled) {
  //   clss.push("pointer-events-none brightness-40");
  // }

  const options = config.getOptions();
  const icon = config.icon;

  return (
    <div className={clss.join(" ")}>
      <div className="mx-3 btn btn-lg btn-square pointer-events-none">
        {icon ? <Icon name={icon} className="text-3xl!" /> : ""}
      </div>
      <div className="flex-1">
        <div className="font-semibold">{config.name}</div>
        <div className="text-base-content/60">{config.description}</div>
      </div>

      <SelectOptions
        options={options}
        disableSearch={options.length < 5}
        defaultValue={config.getDefault()}
      />
    </div>
  );
}
