import { Select } from "@components/shared/selects";
import { Button } from "@components/shared/buttons";
import { Input } from "@components/shared/inputs";
import { Icon } from "@components/icons/google";

import { SlidePanelHeader } from "./utils";

export default function CreateUserPanel() {
  return (
    <div className="w-full h-full flex coll *:not-first:py-12">
      <SlidePanelHeader
        icon="person"
        title="Create a new user"
        description="Add a new user to the system"
      />

      <div className="grid grid-cols-2 gap-x-8 gap-y-4 **:[.field]:h-13 px-8">
        <Input label="Full name" placeholder="Michael R. Jackson" icon="person" />

        <Select
          label="Gender"
          options={[
            { value: "MALE", name: "Male" },
            { value: "FEMALE", name: "Female" },
          ]}
          disableSearch
        />

        <Input
          label="Home Address"
          placeholder="125 Address Way, Town Name, City Name, Country Name."
          icon="location_on"
          style={{ gridColumn: "1 / -1" }}
        />

        <Input label="Phone Number" placeholder="0556 541 221" icon="phone" />
        <Input label="Identify Number" placeholder="055653121144" icon="id_card" />

        <Input label="Date of Birth (mm/dd/yyyy)" type="date" />
        <Input label="Email Address" placeholder="mrjackson@example.com" icon="email" />

        <Select label="User Role" options={[{ value: "ADMIN", name: "Administrator" }]} />

        <Input label="Password" icon="password" type="password" />

        <div className="mt-8" style={{ gridColumn: "1 / -1" }}>
          <Button className="btn-primary btn-soft py-4 w-full">
            <Icon name="send" />
            Submit Info
          </Button>
        </div>
      </div>
    </div>
  );
}
