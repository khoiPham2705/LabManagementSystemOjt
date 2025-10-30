import { Icon } from "@components/icons/google";

type T_RowProps = {
  name: string;
  value: string;
  icon?: string;
};

type T_TableInfoProps = {
  rows: T_RowProps[];
};

export function TableInfoDisplay(props: T_TableInfoProps) {
  const { rows = [] } = props;

  if (!rows.length) {
    return (
      <div className="bg-base-300 rounded-box overflow-hidden shadow-md">
        <div>No information provided</div>
      </div>
    );
  }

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
          {rows.map(({ ...row }) => (
            <RowItem {...row} readOnly={true} />
          ))}
        </tbody>
      </table>
    </div>
  );
}

function RowItem(props: T_RowProps & { readOnly?: boolean }) {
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
          readOnly={props.readOnly}
        />
      </td>
    </tr>
  );
}
