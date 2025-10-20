import { Icon } from "@components/icons/google";
import { Input } from "@components/shared/inputs";

import type { T_RoleDetails } from "@services/data/iam/type";

type T_RoleProps = {
  data?: T_RoleDetails;
};

const HEADER = "px-4 py-6 flex aictr gap-2 bg-base-300 top-0 sticky z-1 shadow-md";

export default function RoleDetails(props: T_RoleProps) {
  const { data } = props;

  if (!data) {
    return;
  }

  return (
    <div key={data._id}>
      <div className={HEADER}>
        <Icon name="info" size="1.2em" />
        <div className="text-xl font-bold">General Info</div>
      </div>
      <div className="flex coll gap-4 *:w-full p-4 animate-fade-in">
        <Input
          type="text"
          icon="text_ad"
          value={data.roleName}
          label="Role Name"
          readOnly
        />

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
        <div className="text-xl font-bold">Privileges ({data.privileges.length})</div>
      </div>
      <div className="animate-fade-in p-2">
        {data.privileges.map((priv) => (
          <div className="p-4 rounded-field mb-2">
            <sub>Role</sub>
            <div className="text-lg">{priv}</div>
          </div>
        ))}
      </div>
    </div>
  );
}
