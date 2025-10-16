import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import { TabMenu } from "@components/shared/tabs";
import useNav from "@hooks/useNav";

import { useHeader } from "@utils/header";

export default function TopNavigationBar() {
  const header = useHeader();

  return (
    <div className="px-4 py-2 gap-5 flex aictr spbtw">
      <div className="flex gap-5 aictr">
        <NavigateNextPrev />

        <Icon name={header.info.icon} size="2.571rem" />

        <div>
          <div className="text-lg font-medium">{header.info.title || "Title"}</div>
          <div className="text-sm text-base-content/50">
            {header.info.description || "Description"}
          </div>
        </div>
      </div>

      <TabMenu tabs={header.info.tabs} tabMinWidth={100} />

      <div className="rounded-box-border px-3">
        <Icon name="search" className="text-base-content/60" />
        <input className="outline-none py-3 px-2 text-sm" placeholder="Search" />
      </div>
    </div>
  );
}

function NavigateNextPrev() {
  const nav = useNav();

  const next = () => nav(1);
  const prev = () => nav(-1);

  return (
    <div className="rounded-box-border flex aictr *:btn-ghost *:btn-sm *:py-2">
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
