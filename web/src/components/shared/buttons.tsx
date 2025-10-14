import { Icon } from "@components/icons/google";
import type React from "react";

type T_Props = {
  loading?: boolean;
  loadingPlaceholder?: string;
  icon?: string;
} & React.ComponentProps<"button">;

export function Button(props: T_Props) {
  const { children, className = "", loading, loadingPlaceholder, icon, ...rest } = props;

  const clss = ["btn h-auto font-[400] shadow-sm border", className];

  if (loading) {
    clss.push("btn-disabled");
  }

  return (
    <button className={clss.join(" ")} {...rest}>
      {loading ? (
        <div className="flex aictr gap-4">
          <span className="loading"></span>
          {loadingPlaceholder}
        </div>
      ) : (
        <>
          {children}
          {!icon || <Icon name={icon} />}
        </>
      )}
    </button>
  );
}
