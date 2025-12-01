// import React, { useState } from "react";
// import ReactSelect, { type StylesConfig } from "react-select";

// export type T_Option = { name?: string; sub?: string; value: string };

// export type T_SelectOptions = {
//   options?: T_Option[];
//   disableSearch?: boolean;
//   width?: string;
//   label?: string;
//   state?: [string, (c: string) => void];
//   className?: string;
//   error?: string;
//   value?: string;
//   onValue?: (value: string) => void;
//   isLoading?: boolean;
// };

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
  const { options = [], disableSearch, label, className = "", value, onValue, error } = props;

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

      <div className={`dropdown ${direction} dropdown-end w-full`} onClick={handleOpen} ref={ref}>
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

            const CLSS = ["rounded-field btn btn-primary btn-ghost w-full h-9 my-[1px] field flex"];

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

type T_MappedValue = {
  value: string;
  label: string;
  display?: React.ReactNode;
};

function defaultFilter(query: string, mapped: T_MappedValue, _index: number) {
  const value = mapped.value.toLowerCase();
  const label = mapped.label.toLowerCase();
  const q = query.toLowerCase();

  return value.includes(q) || label.includes(q);
}

type T_TestSelect<T> = {
  items: T[];
  map: (item: T, index: number) => T_MappedValue;

  filter?: (query: string, item: T, index: number, base: typeof defaultFilter) => boolean;

  label?: string;
  className?: string;
  loading?: boolean;
  loadingPlaceholder?: string;

  onInput?: (value: string, item: T) => void;
};

const defaultDimension = { direction: "", maxHeight: "" };

export function TestSelect<T>(props: T_TestSelect<T>) {
  const self = useRef<HTMLDivElement>(null);

  const [dimension, setDimension] = useState(defaultDimension);

  const { items, map, label, filter, loading, loadingPlaceholder = "Loading . . ." } = props;

  const WrapperClass =
    "hover:bg-primary/10 rounded-field p-2 text-sm transition-background active:translate-y-0. *:w-full";

  function itemShouldAppear(mapped: T_MappedValue, index: number) {
    if (!query) {
      return true;
    }

    if (!filter) {
      return defaultFilter(query, mapped, index);
    }

    return filter(query, items[index], index, defaultFilter);
  }

  const [toggled, setToggled] = useState(false);
  const toggleOff = () => setToggled(false);
  const ignore = (e: React.SyntheticEvent, fn?: (e: React.SyntheticEvent) => void) => {
    e.stopPropagation();
    if (fn) fn(e);
  };

  useEffect(() => {
    if (!toggled) return;
    document.body.addEventListener("mousedown", toggleOff);

    const menu = self.current;
    if (menu) {
      const padding = 16;
      let direction = "dropdown-bottom";

      const { height, y } = menu?.getBoundingClientRect();

      if (y + height > window.innerHeight - padding) {
        direction = "dropdown-top";
      }

      setDimension({ direction, maxHeight: `${window.innerHeight - y - padding}px` });
    }

    return () => {
      document.body.removeEventListener("mousedown", toggleOff);
    };
  }, [toggled]);

  const [currentValue, setCurrentValue] = useState("");

  const [query, setQuery] = useState("");
  const handleOnInput = (e: any) => setQuery(e.target.value);

  function handleItemClick(mapped: T_MappedValue, index: number) {
    return () => {
      setCurrentValue(mapped.value);
      setToggled(false);
      setQuery("");

      if (props.onInput) {
        props.onInput(mapped.value, items[index]);
      }
    };
  }

  function handleToggle() {
    setToggled((a) => (loading ? false : !a));
  }

  const mappedItems = items.map(map);
  const curMapped = mappedItems.find((c) => c.value === currentValue);

  const currentIndex = curMapped ? mappedItems.indexOf(curMapped) : -1;
  const curValue = items[currentIndex] ?? null;

  function handleKeyDown(e: React.KeyboardEvent) {
    if (e.key === "Backspace" && curMapped) {
      setQuery("");
      setCurrentValue("");
    }

    setToggled(true);
  }

  let rendered = 0;

  return (
    <div
      className={`${props.className} dropdown dropdown-open min-w-35 *:w-full`}
      onMouseDown={ignore}
    >
      <div className="label mb-1" role="label">
        {label}
      </div>

      <div
        tabIndex={0}
        role="button"
        className="btn btn-soft bg-transparent p-4! mb-2 inputb"
        onClick={handleToggle}
        style={{ pointerEvents: loading ? "none" : "auto" }}
      >
        {loading ? (
          <div className="flex-1 text-left opacity-65">{loadingPlaceholder}</div>
        ) : (
          <input
            className="outline-0 flex-1"
            placeholder="Select an option . . ."
            value={curMapped ? curMapped.label : query}
            onInput={handleOnInput}
            onKeyDown={handleKeyDown}
          />
        )}

        {loading ? <span className="loading loading-spin"></span> : <Icon name="arrow_drop_down" />}
      </div>
      {!toggled || (
        <div
          tabIndex={-1}
          className="dropdown-content bg-base-300 rounded-box p-2 shadow-sm overflow-y-auto"
          ref={self}
          style={{ maxHeight: dimension.maxHeight }}
        >
          {mappedItems.map((mapped, index) => {
            const { label, value, display } = mapped;

            const shouldAppear = itemShouldAppear(mapped, index);
            if (!shouldAppear) return <div key={mapped.value}></div>;

            rendered += 1;
            return (
              <div className={WrapperClass} key={value} onClick={handleItemClick(mapped, index)}>
                {display ?? label ?? value}
              </div>
            );
          })}

          {rendered ? (
            ""
          ) : (
            <div className="tactr p-2 text-sm opacity-65">No item found for '{query}'</div>
          )}
        </div>
      )}
    </div>
  );
}

// type T_OptionA = { label: string; value: string };

// const CustomSelect: React.FC<T_SelectOptions> = ({
//   options = [],
//   disableSearch = false,
//   width,
//   label,
//   state,
//   className,
//   error,
//   value,
//   onValue,
//   isLoading,
// }) => {
//   const mapped = options.map((o) => ({ ...o, label: o.name ?? "Unnamed option" }));

//   const [currentValue, setCurrentValue] = state ?? useState(value);
//   const current = mapped.find((v) => v.value === currentValue) ?? null;

//   const handleChange = (selected: T_OptionA | null) => {
//     const newValue = selected ? selected.value : "";

//     setCurrentValue(newValue);
//     if (onValue) onValue(newValue);
//   };

//   // Custom styles for width
//   const customStyles: StylesConfig<T_OptionA, false> = {
//     container: (provided) => ({
//       ...provided,
//       width: width || "100%",
//       borderRadius: 0,
//     }),

//     control: () => ({}),
//   };

//   return (
//     <div className={className}>
//       {label && <label className="block mb-1">{label}</label>}
//       <ReactSelect
//         value={current}
//         onChange={handleChange}
//         options={mapped}
//         isSearchable={!disableSearch}
//         styles={customStyles}
//         placeholder="Select an option"
//         classNames={{
//           control: (props) =>
//             "flex border-2 rounded-field " +
//             (props.isFocused ? "border-primary" : "border-base-content/45"),
//           container: () => "font-[inherit] text-sm font-semibold bg-base-200!",
//           valueContainer: () => "",
//           input: () => "text-base-content!",
//           singleValue: () => "text-base-content!",
//           noOptionsMessage: () => "text-primary!",
//           menu: () => "bg-base-200! p-2!",
//           option: (props) => {
//             let base = "p-2 pl-4 rounded-field block";

//             if (props.isFocused && !props.isSelected) {
//               base += " not:hover:bg-primary/15! bg-transparent!";
//             }

//             return props.isSelected
//               ? base + " bg-primary! text-primary-content!"
//               : base + " bg-base-200 hover:bg-primary/15!";
//           },
//         }}
//         loadingMessage={() => "Fetching data . . ."}
//         isLoading={isLoading}
//       />
//       {error && <div style={{ color: "red" }}>{error}</div>}
//     </div>
//   );
// };

// export { CustomSelect as Select };
