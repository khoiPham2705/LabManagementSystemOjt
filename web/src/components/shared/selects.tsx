import { Icon } from "@components/icons/google";
import { useState } from "react";

type T_Option = { name?: string; sub?: string; value: string };

type T_SelectOptions = {
  options?: T_Option[];
  disableSearch?: boolean;
  value?: string;
  defaultValue?: string;
  width?: string;
  state?: [string, React.Dispatch<React.SetStateAction<string>>];
};

export function SelectOptions(props: T_SelectOptions) {
  const { options = [], disableSearch, defaultValue, value } = props;

  const [query, setQuery] = useState("");
  const [__value, __setValue] = props.state ?? useState(value);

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

  const CLSS = "hover:bg-primary! w-full";

  return (
    <select
      className="select w-full"
      tabIndex={0}
      defaultValue={defaultValue}
      value={value}
    >
      {disableSearch || (
        <span className="flex aictr p-2 gap-2 bg-base-200 rounded-field">
          <Icon name="search" size="1em" />
          <input
            className="outline-0!"
            placeholder="Search"
            onInput={handleInput}
            onChange={handleInput}
          />
        </span>
      )}
      {options.map(({ value, sub, name }, i) => {
        return (
          <option
            key={i}
            value={value}
            className={CLSS + clsses[i]}
            onClick={() => __setValue(value)}
          >
            <span className="flex aictr w-full">
              <span className="block flex-1">{name}</span>
              <span data-sub={sub} className="option-sub"></span>
            </span>
          </option>
        );
      })}
    </select>
  );
}
