import { useEffect, useRef, useState } from "react";

import { Icon } from "@components/icons/google";

export type T_Option = { name?: string; sub?: string; value: string };

export type T_SelectOptions = {
  options?: T_Option[];
  disableSearch?: boolean;
  width?: string;
  label?: string;
  state?: [string, (c: string) => void];
  className?: string;
  error?: string;
  value?: string;

  onValue?: (value: string) => void;
};

const DEF_SEL_VAL = "";

export function Select(props: T_SelectOptions) {
  const {
    options = [],
    disableSearch,
    label,
    className = "",
    value,
    onValue,
    error,
  } = props;

  const [__value, __setValue] = props.state ?? useState(value ?? DEF_SEL_VAL);
  const [query, setQuery] = useState("");

  const ref = useRef<HTMLDivElement>(null);
  const [openUp, setOpenUp] = useState(false);

  useEffect(() => {
    if (!onValue) return;
    onValue(__value);
  }, [__value]);

  function shouldAppear(_name = "", _sub = "") {
    if (disableSearch) return true;

    const q = query.toLocaleLowerCase();

    const name = _name?.toLowerCase() ?? "";
    const sub = _sub?.toLowerCase() ?? "";

    const shouldAppear = name.includes(q) || sub.includes(q);
    return shouldAppear;
  }

  function handleSearchInput(e: any) {
    setQuery(e.target.value);
  }

  function optionSelect(value: string) {
    return () => {
      __setValue(value);
    };
  }

  function handleOpen() {
    const el = ref.current;
    if (!el) return;

    const rect = el.getBoundingClientRect();
    const spaceBelow = window.innerHeight - rect.bottom;
    const spaceAbove = rect.top;

    // console.log(spaceAbove, spaceBelow);

    // If not enough room below → open up
    setOpenUp(spaceBelow < 300 && spaceAbove > spaceBelow);
  }

  const direction = openUp ? "dropdown-top" : "dropdown-bottom";

  const cur = options.find((o) => o.value === __value);

  return (
    <div className={["w-auto", className].join(" ")}>
      <label className="ml-1">{label}</label>

      <div
        className={`dropdown ${direction} dropdown-end w-full`}
        onClick={handleOpen}
        ref={ref}
      >
        <div
          tabIndex={0}
          className={
            "input h-9.5 m-1 w-full field cursor-default shadow-sm bg-transparent" +
            (error ? " input-error" : "")
          }
        >
          <div className="flex-1 text-left!">{cur ? cur.name : "Select an value"}</div>
          <Icon name="arrow_drop_down" />
        </div>

        <div
          className="overflow-y-auto dropdown-content bg-base-200 min-w-full rounded-field max-h-[40vh] p-2"
          tabIndex={0}
        >
          {disableSearch || (
            <div className="flex aictr p-2 gap-2 border-2 border-primary/50 bg-base-200 rounded-field sticky top-0">
              <Icon name="search" size="1em" />
              <input
                className="outline-0! input-sm w-full"
                placeholder="Search"
                onInput={handleSearchInput}
                onChange={handleSearchInput}
              />
            </div>
          )}

          {options.map(({ value, sub, name }, i) => {
            const selected = value === __value;

            const CLSS = [
              "rounded-field btn btn-primary btn-ghost w-full h-9 my-[1px] field flex",
            ];

            if (selected) {
              CLSS.push(" btn-soft");
            } else if (!shouldAppear(name, sub)) {
              CLSS.push("hidden");
            }

            return (
              <div key={i} className={CLSS.join(" ")} onClick={optionSelect(value)}>
                <Icon name="check" style={{ opacity: selected ? 1 : 0 }} />
                <div className="flex aictr w-full text-left">
                  <div className="block flex-1">{name}</div>
                  <div data-sub={sub} className="option-sub text-xs font-light">
                    {sub}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      <div className="text-xs text-error pt-2">
        <span className="">{!error || "* " + error}</span>
      </div>
    </div>
  );
}
