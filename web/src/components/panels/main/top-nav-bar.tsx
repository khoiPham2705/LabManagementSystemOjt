import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import { TabMenu } from "@components/shared/tabs";

import useNav from "@hooks/use-nav";

import { useSettings } from "@services/settings/context";
import { format, getLocalTimeAtGMT, gmtIsLocal } from "@utils/date";
import { useHeader } from "@utils/header";
import { useEffect, useRef, useState } from "react";

export default function TopNavigationBar() {
  const { info, currentTab, setCurrentTab } = useHeader();

  const hidden = info.title === "dev_zone";

  return (
    <div className="px-4 h-19 gap-5 flex aictr spbtw" style={{ display: hidden ? "none" : "" }}>
      <div className="flex gap-5 aictr">
        <NavigateNextPrev />

        <Icon name={info.icon} size="2.571rem" />

        <div>
          <div className="text-lg font-bold">{info.title || "Title"}</div>
          <div className="text-sm text-base-content/50">{info.description || "Description"}</div>
        </div>
      </div>

      <div className="flex-1 flex jcctr">
        <TabMenu tabs={info.tabs} tabMinWidth={100} state={[currentTab, setCurrentTab]} />
      </div>

      <TimezoneDisplay />
    </div>
  );
}

function TimezoneDisplay() {
  const clockRef = useRef<HTMLDivElement>(null);

  const nav = useNav();
  const settings = useSettings();
  const zone = settings.get("display_time_zone");

  const [_, setTZ] = useState<{ value: string; name: string } | null>(null);

  const reloadTZ = () => setTZ(zone?.getCurrent());
  const reloadTS = (tz: string = "+0000") => {
    if (clockRef.current) {
      const l = getLocalTimeAtGMT(tz);
      clockRef.current.innerText = format(l, "EEEE 'at' hh:mm:ss aa");
    }

    requestAnimationFrame(() => reloadTS(zone.getValue()));
  };

  useEffect(() => {
    zone.on("value", reloadTZ);
    setTZ(zone.getCurrent());

    const f = requestAnimationFrame(() => reloadTS(zone.getValue()));

    return () => {
      settings.emitter.off("value", reloadTZ);
      cancelAnimationFrame(f);
    };
  }, [zone]);

  const tz = _ ?? { value: "0000", name: "London" };
  const localized = getLocalTimeAtGMT(tz.value);
  const tzMismatched = !gmtIsLocal(tz.value);

  let clss = "font-mono btn btn-soft coll aiend py-1! h-auto!";

  if (tzMismatched) clss += " btn-warning tooltip tooltip-warning tooltip-left";

  return (
    <div
      className={clss}
      data-tip="Timezone does not match with local time"
      onClick={() => nav("/settings#display_time_zone")}
    >
      <div className="text-xs">
        {tz.name} (GMT{tz.value}) | {format(localized, "MMMM dd, yyyy")}
      </div>
      <div ref={clockRef}>-</div>
    </div>
  );
}

function NavigateNextPrev() {
  const nav = useNav();

  const next = () => nav(1);
  const prev = () => nav(-1);

  return (
    <div className="rounded-box-border flex aictr *:btn-ghost *:btn-md *:py-3">
      <Button onClick={prev}>
        <Icon name="chevron_left" />
      </Button>
      <div className="h-6 w-0.5 bg-base-content/10"></div>
      <Button onClick={next}>
        <Icon name="chevron_right" />
      </Button>
    </div>
  );
}
