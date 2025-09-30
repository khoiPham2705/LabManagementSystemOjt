import { Icon } from "@components/icons/google";
import { useState } from "react";

type T_Option = { name?: string; sub?: string; value: string };

type T_SelectOptions = {
  options?: T_Option[];
  disableSearch?: boolean;
  value?: string;
  defaultValue?: string;
};

export function SelectOptions(props: T_SelectOptions) {
  const [query, setQuery] = useState("");
  const { options = [], disableSearch, defaultValue, value } = props;

  const clsses = options.map((o) => {
    if (disableSearch) return "";

    const q = query.toLocaleLowerCase();

    const name = o.name?.toLowerCase() ?? "";
    const sub = o.sub?.toLowerCase() ?? "";

    const shouldAppear = name.includes(q) || sub.includes(q);

    if (!shouldAppear) {
      return "hidden";
    }

    return "";
  });

  function handleInput(e: any) {
    setQuery(e.target.value);
  }

  const CLSS = "hover:bg-primary!";

  return (
    <select className="select" tabIndex={0} defaultValue={defaultValue}>
      {disableSearch || (
        <div className="flex aictr p-2 gap-2 bg-base-200 rounded-field">
          <Icon name="search" size="1em" />
          <input
            className="outline-0!"
            placeholder="Search"
            onInput={handleInput}
            onChange={handleInput}
          />
        </div>
      )}
      {options.map(({ value, sub, name }, i) => {
        return (
          <option key={i} value={value} className={CLSS + clsses[i]}>
            <div className="flex aictr w-full">
              <div className="flex-1">{name}</div>
              <div data-sub={sub} className="option-sub"></div>
            </div>
          </option>
        );
      })}
    </select>
  );
}
