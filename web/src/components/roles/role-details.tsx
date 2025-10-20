import { Icon } from "@components/icons/google";
import { Input } from "@components/shared/inputs";

import type { T_RoleDetails } from "@services/data/iam/type";

type T_RoleProps = {
  data?: T_RoleDetails;
};

const HEADER =
  "text-xl font-bold px-4 py-6 flex aictr gap-2 bg-base-300 top-0 sticky z-1 border-b-2 border-base-200";

export default function RoleDetails(props: T_RoleProps) {
  const { data } = props;

  if (!data) {
    return;
  }

  return (
    <div className="animate-fade-in" key={data._id}>
      <div className={HEADER}>
        <Icon name="info" size="1.2em" />
        General Info
      </div>
      <div className="flex coll gap-4 *:w-full p-4">
        <Input type="text" icon="text_ad" value={data.roleName} label="Role Name" />

        <div>
          <div className="mb-1">Description</div>
          <textarea
            className="textarea max-h-30 min-h-30 w-full outline-0!"
            value={data.roleDescription}
            readOnly
          ></textarea>
        </div>
      </div>
      <div className={HEADER}>
        <Icon name="shield" size="1.2em" />
        Privileges ({data.privileges.length})
      </div>
      <div className="p-4">
        {data.privileges.map((priv) => (
          <div className="bg-base-100 p-4 rounded-field mb-2">
            <sub>Role</sub>
            <div className="text-lg">{priv}</div>
          </div>
        ))}
      </div>
    </div>
  );
}
