import { useState } from "react";

type T_TabsProps = {
  tabs?: string[];
  tabMinWidth?: number | string;
  state?: [string, (s: string) => void];
};

// const Divider = () => <div className="h-4 w-0.5 bg-base-content/10 my-auto mx-2"></div>;

export function TabMenu(props: T_TabsProps) {
  const { tabs = [], tabMinWidth: minWidth, state } = props;

  const [activeItem, setActiveItem] = state ?? useState("");

  const setTab = (i: string) => () => setActiveItem(i);

  if (!tabs.length) {
    return <></>;
  }

  return (
    <div role="tablist" className="tabs tabs-box rounded-full gap-1 p-2">
      {tabs.map((tab, i) => {
        return (
          <Tab
            active={activeItem === tab}
            onClick={setTab(tab)}
            style={{ minWidth }}
            key={i}
          >
            {tab}
          </Tab>
        );
      })}
    </div>
  );
}

export function Tab({
  active,
  className = "",
  children,
  ...rest
}: React.ComponentProps<"span"> & { active?: boolean }) {
  const clss = ["tab rounded-full! flex aictr jcctr h-12 px-8", className];

  if (active) {
    clss.push("bg-primary! text-primary-content! font-bold!");
  }

  return (
    <span role="tab" className={clss.join(" ")} {...rest}>
      {children}
    </span>
  );
}
