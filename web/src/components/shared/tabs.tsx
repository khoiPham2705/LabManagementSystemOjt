import { useState } from "react";

type T_TabsProps = {
  tabs?: string[];
  tabMinWidth?: number | string;
};

const Divider = () => <div className="h-4 w-0.5 bg-base-content/10 my-auto mx-2"></div>;

export function TabMenu(props: T_TabsProps) {
  const [activeIndex, setActiveIndex] = useState(0);

  const { tabs = [], tabMinWidth: minWidth } = props;

  const setTab = (i: number) => () => setActiveIndex(i);

  return (
    <div role="tablist" className="tabs tabs-box rounded-box-border!">
      {tabs.map((tab, i) => {
        return (
          <>
            <Tab
              active={activeIndex === i}
              onClick={setTab(i)}
              style={{ minWidth }}
              key={i}
            >
              {tab}
            </Tab>
            {i + 1 === tabs.length || <Divider />}
          </>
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
  const clss = ["tab transition-all", className];

  if (active) {
    clss.push("bg-primary! text-primary-content! rounded-full!");
  }

  return (
    <span role="tab" className={clss.join(" ")} {...rest}>
      {children}
    </span>
  );
}
