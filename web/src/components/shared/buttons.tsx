import { Icon } from "@components/icons/google";
import type React from "react";

type T_Props = {
  loading?: boolean;
  loadingPlaceholder?: string;
  icon?: string;
} & React.ComponentProps<"button">;

export function Button(props: T_Props) {
  const { children, className = "", loading, loadingPlaceholder, icon, ...rest } = props;

  const clss = ["btn h-auto py-2 font-regular hover:shadow-sm transition-all", className];

  if (loading) {
    clss.push("btn-disabled");
  }

  return (
    <button className={clss.join(" ")} {...rest}>
      {loading ? (
        <>
          {loadingPlaceholder}
          <span className="loading"></span>
        </>
      ) : (
        <>
          {children}
          {!icon || <Icon name={icon} />}
        </>
      )}
    </button>
  );
}
