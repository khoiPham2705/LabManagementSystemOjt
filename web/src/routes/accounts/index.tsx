import { MyTable } from "@components/shared/tables";
import { AppHeader } from "@utils/header";
import { CustomRouteElement, useRouteData } from "@utils/routes";

const testData = [
  {
    ID: "user-001",
    EmailAddress: "fredrich.james@example.com",
    FullName: "James Fredrichson",
    RegisteredDate: "27/08/2025 - 17:06:35",
    Role: "User",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-002",
    EmailAddress: "elizabeth18@robinson-park.com",
    FullName: "Michael Salazar",
    RegisteredDate: "24/08/2025 - 12:32:12",
    Role: "User",
    Status: "Inactive",
    Notes: "User requested removal",
  },
  {
    ID: "user-003",
    EmailAddress: "zcantrell@rice.info",
    FullName: "Gwendolyn Leonard",
    RegisteredDate: "22/08/2025 - 13:02:31",
    Role: "User",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-004",
    EmailAddress: "mosmatthew@montgomery.com",
    FullName: "Jorge Barnes",
    RegisteredDate: "20/08/2025 - 09:06:55",
    Role: "User",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-005",
    EmailAddress: "georgepowell@fowler-burton.com",
    FullName: "James Barnes",
    RegisteredDate: "17/08/2025 - 21:02:29",
    Role: "Administrator",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-006",
    EmailAddress: "garciaxavier@gmail.com",
    FullName: "Donald Barry",
    RegisteredDate: "15/08/2025 - 08:02:35",
    Role: "Lab Manager",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-007",
    EmailAddress: "angelaofarmer@rubio.com",
    FullName: "Daniel Lopez",
    RegisteredDate: "10/08/2025 - 11:55:05",
    Role: "Service",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-008",
    EmailAddress: "elizabeth18@robinson-park.com",
    FullName: "Michael Salazar",
    RegisteredDate: "24/08/2025 - 12:32:12",
    Role: "User",
    Status: "Inactive",
    Notes: "User requested removal",
  },
  {
    ID: "user-009",
    EmailAddress: "zcantrell@rice.info",
    FullName: "Gwendolyn Leonard",
    RegisteredDate: "22/08/2025 - 13:02:31",
    Role: "User",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-010",
    EmailAddress: "mosmatthew@montgomery.com",
    FullName: "Jorge Barnes",
    RegisteredDate: "20/08/2025 - 09:06:55",
    Role: "Service",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-011",
    EmailAddress: "georgepowell@fowler-burton.com",
    FullName: "James Barnes",
    RegisteredDate: "17/08/2025 - 21:02:29",
    Role: "Administrator",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-012",
    EmailAddress: "garciaxavier@gmail.com",
    FullName: "Donald Barry",
    RegisteredDate: "15/08/2025 - 08:02:35",
    Role: "Lab Manager",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-013",
    EmailAddress: "angelaofarmer@rubio.com",
    FullName: "Daniel Lopez",
    RegisteredDate: "10/08/2025 - 11:55:05",
    Role: "Service",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-014",
    EmailAddress: "garciaxavier@gmail.com",
    FullName: "Donald Barry",
    RegisteredDate: "15/08/2025 - 08:02:35",
    Role: "Lab Manager",
    Status: "Active",
    Notes: "-",
  },
  {
    ID: "user-015",
    EmailAddress: "angelaofarmer@rubio.com",
    FullName: "Daniel Lopez",
    RegisteredDate: "10/08/2025 - 11:55:05",
    Role: "Service",
    Status: "Active",
    Notes: "Temporary Guest Account",
  },
  {
    ID: "user-016",
    EmailAddress: "garciaxavier@gmail.com",
    FullName: "Donald Barry",
    RegisteredDate: "15/08/2025 - 08:02:35",
    Role: "Lab Manager",
    Status: "Active",
    Notes: "-",
  },
];

const testLoaderFunc = (): Promise<typeof testData> =>
  new Promise((res, _rej) => {
    const func = () => res(testData);
    // const func = () => rej(new Error("This is unacceptable, call the manager."));
    setTimeout(func, Math.random() * 0);
  });

function AccountsRender() {
  const loaded = useRouteData<typeof testData>();

  const displayCol = [
    { name: "ID", key: "ID", width: "w-24" },
    { name: "Email Address", key: "EmailAddress", width: "auto" },
    { name: "Full Name", key: "FullName", width: "auto" },
    { name: "Registered Date", key: "RegisteredDate", width: "auto" },
    { name: "Role", key: "Role", width: "w-32" },
    { name: "Status", key: "Status", width: "w-32" },
    { name: "Notes", key: "Notes", width: 140 },
  ];

  return (
    <div className="content-wrapper">
      <AppHeader
        title="Accounts & Roles"
        description="System's registered accounts and roles"
        icon="user_attributes"
      />

      <div className="h-12"></div>
      <div className="flex-1 mx-4">
        <MyTable
          renderArr={loaded.data}
          columns={displayCol.map((col) => {
            return {
              width: col.width,
              render(item) {
                return item[col.key];
              },
              header: col.name,
            };
          })}
          rowClassName="py-2.5"
          headerClassName=""
          footerClassName="border-t-1 border-base-content/10"
          onRowContextMenu={() => {}}
        />
      </div>
    </div>
  );
}

export default function AccountsRouteItem() {
  return <CustomRouteElement element={<AccountsRender />} loader={testLoaderFunc} />;
}
