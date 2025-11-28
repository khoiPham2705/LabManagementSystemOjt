import { useEffect, useRef, useState } from "react";

type TabsProps = {
  tabs?: string[];
  tabMinWidth?: number | string;
  state?: [string, (s: string) => void];
  defaultTab?: string;
};

type TabProps = React.ComponentProps<"button"> & {
  active?: boolean;
  minWidth?: number | string;
};

export function TabMenu({ tabs = [], tabMinWidth, state, defaultTab }: TabsProps) {
  const tabRef = useRef<HTMLElement | null>(null);
  const [transform, setTransform] = useState<{ width: number; transform: string }>();

  const [internalActiveTab, setInternalActiveTab] = useState(defaultTab || tabs[0] || "");
  const [activeTab, setActiveTab] = state ?? [internalActiveTab, setInternalActiveTab];

  useEffect(() => {
    const el = document.getElementById(`tabitem-${activeTab}`);
    const tab = tabRef.current;
    if (!el || !tab) {
      return setTransform(undefined);
    }

    const { width, left } = el.getBoundingClientRect();
    const { left: offset } = tab.getBoundingClientRect();
    setTransform({ width, transform: `translateX(${left - offset}px)` });
  }, [activeTab]);

  const handleTabClick = (tab: string) => {
    setActiveTab(tab);
  };

  if (!tabs.length) {
    return null;
  }

  return (
    <div
      role="tablist"
      className="bg-base-200 rounded-full p-1 shadow-md inline-flex gap-1 overflow-x-auto relative"
      ref={tabRef as any}
    >
      <Tab style={transform} className="absolute left-0 top-1 bg-primary z-0" />

      {tabs.map((tab, index) => (
        <Tab
          key={`${tab}-${index}`}
          id={`tabitem-${tab}`}
          active={activeTab === tab}
          onClick={() => handleTabClick(tab)}
          minWidth={tabMinWidth}
          className={transform ? "z-1 bg-transparent!" : "z-1"}
        >
          {tab}
        </Tab>
      ))}
    </div>
  );
}

export function Tab({
  active = false,
  minWidth,
  className = "",
  children,
  ref: any,
  ...rest
}: TabProps) {
  const baseClasses =
    "rounded-full px-6 py-2 h-10 transition-all duration-200 font-medium cursor-pointer text-sm";

  const stateClasses = active
    ? "bg-primary text-primary-content shadow-sm"
    : "hover:bg-base-content/5 text-base-content";

  const combinedClasses = `${baseClasses} ${stateClasses} ${className}`.trim();

  const style = minWidth ? { minWidth } : undefined;

  return (
    <button
      role="tab"
      type="button"
      aria-selected={active}
      className={combinedClasses}
      style={style}
      {...rest}
    >
      {children}
    </button>
  );
}
