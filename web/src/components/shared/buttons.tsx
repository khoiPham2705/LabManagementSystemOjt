import type React from "react";

export function Button(props: React.ComponentProps<"button">) {
  const { className = "", ...rest } = props;

  const classStr = ["btn text-base h-auto font-[400]", className].join(" ");

  return <button className={classStr} {...rest}></button>;
}
