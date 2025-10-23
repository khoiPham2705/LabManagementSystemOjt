import { format } from "date-fns";

import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

import { useRouteData } from "@utils/routes";
import { parsePhoneNum } from "@utils/parsers";

import type { T_UserDetails } from "@services/data/iam/type";

export default function AccountInfoDetails() {
  const { data } = useRouteData<T_UserDetails>();

  return (
    <div className="content-wrapper flex-row py-8 overflow-y-auto">
      <div className="w-3/10 max-w-100 px-8 sticky top-0">
        <div className="aspect-square bg-base-300 rounded-box flex aictr jcctr shadow-md">
          <Icon name="person" size="4rem" />
        </div>

        <div className="*:w-full *:h-14 *:my-2 *:btn *:btn-soft mt-2">
          <Button icon="edit">Edit Info</Button>
          <Button className="btn-error" icon="person_remove">
            Remove User
          </Button>
        </div>
      </div>

      <div className="flex-1 pr-4">
        <div className="flex coll gap-2 p-6 rounded-box bg-base-300 shadow-md">
          <div className="text-base-content/60">Account Details</div>
          <div className="text-3xl font-semibold">{data.fullName}</div>
          <div className="text-md">{data.email}</div>
        </div>

        <div className="h-1 w-32 mx-auto my-4 bg-base-content/60 rounded-full"></div>

        <TableInfoDisplay info={data} />
      </div>
    </div>
  );
}

function TableInfoDisplay({ info }: { info?: T_UserDetails }) {
  if (!info) {
    return <div className="bg-base-200 rounded-box">No information provided</div>;
  }

  const phone = parsePhoneNum(info.phoneNumber);

  const lastLoginAt = info.lastLoginAt
    ? format(info.lastLoginAt, "EEEE, MMMM dd, yyyy - hh:mm:ss")
    : "-";

  return (
    <div className="bg-base-300 rounded-box overflow-hidden shadow-md">
      <table className="table table-md table-zebra select-text">
        <thead>
          <tr>
            <th className="max-w-80 w-3/10 min-w-45"></th>
            <th></th>
          </tr>
        </thead>

        <tbody>
          <RowItem name="Full Name" icon="badge" value={info.fullName} />

          <RowItem icon="shield" name="Role" value={info.role?.name ?? ""} />

          <RowItem icon="transgender" name="Gender" value={info.gender.toLowerCase()} />

          <RowItem icon="email" name="Email" value={info.email} />

          <RowItem icon="home" name="Home Address" value={info.address} />

          <RowItem
            icon="phone"
            name="Phone Number"
            value={`(+${phone.code}) ${phone.number}`}
          />

          <RowItem
            icon="id_card"
            name="Identify Number"
            value={info?.identifyNumber.replace(/(.{3})/g, "$1 ")}
          />

          <RowItem icon="login" name="Last login at" value={lastLoginAt} />
        </tbody>
      </table>
    </div>
  );
}

type T_RowProps = {
  name: string;
  value: string;
  icon?: string;
};

function RowItem(props: T_RowProps) {
  const { name, value, icon = "" } = props;

  return (
    <tr className="*:p-2!">
      <td className="text-base-content/70">
        <Icon name={icon} className="mx-3 mb-1" />
        {name}
      </td>
      <td>
        <input
          className="input outline-0! border-0! m-0! h-12 w-full read-only:bg-transparent"
          value={value}
          spellCheck="false"
          readOnly={true}
        />
      </td>
    </tr>
  );
}
