import type { T_RoleDetails } from "@services/data/iam/type";

type T_RoleProps = {
  data?: T_RoleDetails;
} & React.ComponentProps<"div">;

export default function RoleItem(props: T_RoleProps) {
  const { data, className, ...rest } = props;

  if (!data) {
    return;
  }

  const CLSS = [
    "rounded-box bg-base-300 p-4 pb-8 outline-2 outline-transparent hover:outline-primary transition-all",
  ];

  if (className) {
    CLSS.push(className);
  }

  return (
    <div className={CLSS.join(" ")} {...rest}>
      <div className="flex aictr spbtw">
        <div className="text-md font-semibold">
          {data.roleName} ({data.privileges.length})
        </div>
        <div className="text-xs">{data.roleCode}</div>
      </div>

      <div className="mt-2">
        <span className="text-sm">{data.roleDescription}</span>
      </div>
    </div>
  );
}
