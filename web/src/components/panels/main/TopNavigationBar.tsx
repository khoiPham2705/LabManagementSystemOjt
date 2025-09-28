import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import { TabMenu } from "@components/shared/tabs";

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

      <TabMenu tabs={["Accounts", "Roles"]} tabMinWidth={100} />

      <div className="rounded-box-border px-3">
        <Icon name="search" className="text-base-content/60" />
        <input className="outline-none py-3 px-2 text-sm" placeholder="Search" />
      </div>
    </div>
  );
}

function NavigateNextPrev() {
  return (
    <div className="rounded-box-border flex aictr *:btn-ghost *:btn-sm *:py-2">
      <Button>
        <Icon name="chevron_left" />
      </Button>
      <div className="h-6 w-0.5 bg-base-content/10"></div>
      <Button>
        <Icon name="chevron_right" />
      </Button>
    </div>
  );
}
