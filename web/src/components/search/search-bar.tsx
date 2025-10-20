import { Icon } from "@components/icons/google";
import type { T_InputProps } from "@components/shared/inputs";
import { useEffect, useState } from "react";

type T_SearchInputProps = T_InputProps & {};

export default function SearchInput(props: T_SearchInputProps) {
  const [local, setLocal] = useState("");
  const { placeholder = "Search", onValue, className } = props;

  function handleInput(e: any) {
    setLocal(e.target.value);
  }

  function clear() {
    setLocal("");
  }

  const _onValue = onValue ?? (() => {});

  useEffect(() => {
    console.log("Search input changed:", local);
    _onValue(local);
  }, [local]);

  const CLSS = [
    "bg-base-100 outline-2 outline-base-content/20 flex aictr overflow-visible rounded-box",
  ];

  if (className) {
    CLSS.push(className);
  }

  return (
    <div className={CLSS.join(" ")}>
      <div className="px-3">
        <Icon name="search" className="text-base-content/60" />
      </div>

      <input
        className="outline-none py-3 text-sm flex-1"
        placeholder={placeholder}
        onInput={handleInput}
        onChange={handleInput}
        value={local}
      />

      <div className="tooltip tooltip-top" data-tip="Clear search query">
        <button
          className="btn btn-ghost btn-sm btn-warning rounded-box m-1"
          onClick={clear}
        >
          <Icon name="close" />
        </button>
      </div>
    </div>
  );
}
