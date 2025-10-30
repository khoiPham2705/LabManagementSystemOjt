import type { T_RoleBasic } from "@services/data/iam/type";

type T_RoleProps = {
  data?: T_RoleBasic;
  active?: boolean;
} & React.ComponentProps<"div">;

export default function RoleItem(props: T_RoleProps) {
  const { data, className, active, ...rest } = props;

  if (!data) {
    return;
  }

  const CLSS = [
    "rounded-box bg-base-300 p-4 pb-8 outline-2 outline-[#0000] hover:outline-primary transition-all",
  ];

  if (className) {
    CLSS.push(className);
  }

  if (active) {
    CLSS.push("sp-gradient");
  }

  return (
    <div className={CLSS.join(" ")} {...rest}>
      <div className="flex aictr spbtw">
        <div className="text-md font-semibold">{data.name}</div>
        <div className="text-sm">{data.privileges.length} privileges</div>
      </div>

      <div className="text-xs">{data.code}</div>

      <div className="mt-2">
        <span className="text-sm">{data.description || "No description provided"}</span>
      </div>
    </div>
  );
}
