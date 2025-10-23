import { useSearchParams } from "react-router";

import { Icon } from "@components/icons/google";
import { useEffect, useState } from "react";

type T_SearchInputProps = {
  onValue?: (v: string) => void;
  onSubmit?: (v: string) => void;
  className?: string;
  placeholder?: string;
};

export default function SearchInput(props: T_SearchInputProps) {
  const { placeholder = "Search", className, onValue, onSubmit } = props;

  const [params, setSearchParams] = useSearchParams();
  const query = params.get("query") ?? "";

  const [local, setLocal] = useState("");

  useEffect(() => {
    const opt = { replace: true };

    if (!local) {
      setSearchParams({}, opt);
      return;
    }

    setSearchParams({ query: local }, opt);
  }, [local]);

  useEffect(() => {
    setLocal(query);
  }, []);

  function handleKey(e: React.KeyboardEvent) {
    if (e.key !== "Enter") return;
    handleSubmit();
  }

  function handleInput(e: any) {
    const value = e.target.value;

    setLocal(value);

    if (onValue) {
      onValue(value);
    }
  }

  function handleSubmit() {
    if (!onSubmit) return;
    onSubmit(query);
  }

  const clear = () => setLocal("");

  const CLSS = [
    "flex aictr overflow-visible rounded-box h-13 border-2 border-base-content/10",
  ];

  if (className) CLSS.push(className);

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
        onKeyDown={handleKey}
        value={local}
      />

      <div className="tooltip tooltip-top" data-tip="Clear search query">
        <button className="btn btn-ghost btn-sm btn-warning" onClick={clear}>
          <Icon name="close" />
        </button>
      </div>

      <button className="btn btn-sm btn-secondary mx-2" onClick={handleSubmit}>
        Search
      </button>
    </div>
  );
}
