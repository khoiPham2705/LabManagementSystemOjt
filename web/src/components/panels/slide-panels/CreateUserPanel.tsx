import { SlidePanelHeader } from "./utils";

export default function CreateUserPanel() {
  return (
    <div className="w-full">
      <SlidePanelHeader
        icon="person"
        title="Create a new user"
        description="Add a new user to the system"
      />
    </div>
  );
}
