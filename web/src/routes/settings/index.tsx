import { useEffect, useState } from "react";

import { SearchInput } from "@components/custom";
import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import { Select } from "@components/shared/selects";

import { useQuery } from "@hooks/use-query";

import { useSettings } from "@services/settings/context";
import type { I_Configuration } from "@services/settings/type";

import { AppHeader } from "@utils/header";
import { useLocation } from "react-router";

export default function SettingsRouteItem() {
  return (
    <>
      <AppHeader
        icon="settings"
        title="Settings & Preferences"
        description="Manage account details and application configuration"
      />
      <SettingsPanel />
    </>
  );
}

function SettingsPanel() {
  const { hash } = useLocation();

  const settings = useSettings();
  const list = settings.getAll();

  const { query, setQuery } = useQuery();

  function getWrapperClass(name: string) {
    if (hash === "#" + name) {
      return {
        className: "*:bg-primary/20 animate-pulse",
        style: {
          animationDuration: "0.6s",
          animationIterationCount: 4,
        },
        onClick: () => (location.hash = ""),
      };
    }

    return {};
  }

  const render = list.filter((o) => {
    const name = o.config.name.toLowerCase();
    const description = o.config.description.toLowerCase();
    const q = query.toLowerCase();

    return name.includes(q) || description.includes(q);
  });

  return (
    <div className="content-wrapper">
      <div className="space-y-2 flex-1 overflow-y-auto">
        <div className="pl-6 py-4 sticky top-0bg-base-100">
          <SearchInput onValue={setQuery} className="w-100" />
        </div>
        {render.length ? (
          render.map((option) => (
            <div key={option.name} {...getWrapperClass(option.name)}>
              <ConfigDisplay {...option} key={option.name} />
            </div>
          ))
        ) : (
          <div className="flex coll aictr jcctr h-1/2 gap-8">
            <Icon name="search_off" size={79} />
            <div className="text-lg">No settings found for '{query}'</div>
          </div>
        )}
      </div>
    </div>
  );
}

type T_ConfigDisplay = { config: I_Configuration<string> };

function ConfigDisplay(props: T_ConfigDisplay) {
  const { config } = props;
  const options = config.getOptions();
  const defVal = config.getDefault();
  const icon = config.icon;

  // const defOpt = options.find((o) => o.value === defVal);

  // if (disabled) {
  //   clss.push("pointer-events-none brightness-40");
  // }
  const [local, setLocal] = useState(config.getValue());
  const isDefaultValue = local === defVal;

  function onLocalInput(v: string) {
    config.setValue(v);
  }

  useEffect(() => {
    config.on("value", setLocal);

    return () => config.off("value", setLocal);
  }, [config]);

  function restoreToDef() {
    if (isDefaultValue) return;
    onLocalInput(defVal);
  }

  const clss = ["setting-option p-4 rounded-field flex gap-4 aictr transition-all"];

  return (
    <div className={clss.join(" ")}>
      <div className="mx-3 btn btn-lg btn-square pointer-events-none">
        {icon ? <Icon name={icon} className="text-3xl!" /> : ""}
      </div>
      <div className="flex-1">
        <div className="font-semibold">{config.name}</div>
        <div className="text-base-content/60">{config.description}</div>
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
          <Select
            options={options}
            disableSearch={options.length < 5}
            state={[local, onLocalInput]}
          />
        </div>
      </div>
    </div>
  );
}
