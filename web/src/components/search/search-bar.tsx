import { Icon } from "@components/icons/google";
import type { T_InputProps } from "@components/shared/inputs";

type T_SearchInputProps = T_InputProps & {};

export default function SearchInput(props: T_SearchInputProps) {
  const { placeholder = "Search" } = props;

  return (
    <div className="rounded-box-border flex aictr overflow-visible incest-shadow">
      <div className="px-3">
        <Icon name="search" className="text-base-content/60" />
      </div>

      <input className="outline-none py-3 text-sm flex-1" placeholder={placeholder} />

      <div className="tooltip tooltip-top" data-tip="Clear search query">
        <button className="btn btn-ghost btn-sm btn-warning rounded-full m-1">
          <Icon name="close" />
        </button>
      </div>
    </div>
  );
}
