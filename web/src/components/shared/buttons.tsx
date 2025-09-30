import type React from "react";

type T_Props = {
  loading?: boolean;
  loadingPlaceholder?: string;
} & React.ComponentProps<"button">;

export function Button(props: T_Props) {
  const { children, className = "", loading, loadingPlaceholder, ...rest } = props;

  const clss = ["btn text-base h-auto font-[400]", className];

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
        children
      )}
    </button>
  );
}
