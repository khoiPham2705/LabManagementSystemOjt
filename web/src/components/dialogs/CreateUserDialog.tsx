import { useState } from "react";

import useFormFields from "@components/shared/forms";
import { SelectOptions } from "@components/shared/selects";
import { useAppData } from "@services/data/context";
import { useToaster } from "@components/toaster";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import { validateEmail, validateNotEmpty, validatePassword } from "@utils/validators";

const defaultField = {
  fullName: "",
  identifyNumber: "",
  email: "",
  phoneNumber: "",
  dateOfBirth: "",
  address: "",
  password: "",
  // gender: "",
  // role: "",
};

export default function useUserDialog() {
  const { auth } = useAppData();
  const toaster = useToaster();

  const [isOpen, setIsOpen] = useState(false);
  const genderState = useState("MALE");
  const roleState = useState("  ");

  const Form = useFormFields({
    fields: defaultField,
    options: {
      fullName: {
        label: "Full name",
        validators: [validateNotEmpty("Full Name")],
        icon: "badge",
      },
      email: {
        label: "Email",
        validators: [validateNotEmpty("Email"), validateEmail],
        icon: "email",
      },
      password: {
        label: "Password",
        validators: [validateNotEmpty("Password"), validatePassword],
        type: "password",
        icon: "password",
      },
      identifyNumber: {
        label: "Identify number",
        validators: [validateNotEmpty("Identify number")],
        icon: "id_card",
      },
      phoneNumber: {
        label: "Phone Number",
        validators: [validateNotEmpty("Phone number")],
        icon: "phone_enabled",
      },
      dateOfBirth: { label: "Date of birth (mm/dd/yyyy)", type: "date", icon: "cake" },
      address: {
        label: "Address",
        validators: [validateNotEmpty("Address")],
        icon: "location_on",
      },
    },
    async onSubmitAsync({ state }) {
      try {
        await auth.createUser({
          fullName: state.fullName.value,
          email: state.email.value,
          password: state.password.value,
          identifyNumber: state.identifyNumber.value,
          phoneNumber: state.phoneNumber.value,
          dateOfBirth: state.dateOfBirth.value,
          address: state.address.value,
          gender: genderState[0],
          role: roleState[0],
        });

        toaster.success("New user created!");
        setIsOpen(false);
      } catch (err: any) {
        toaster.error(err.message);
      }
    },
  });

  function open() {
    setIsOpen(true);
  }

  async function submitForm() {
    try {
      await Form.submit();
    } catch (err: any) {
      toaster.error(err.message);
    }
  }

  const Component = (
    <div
      className="fixed top-0 left-0 w-full h-full bg-black/50"
      style={{ transform: isOpen ? "" : "scale(0)" }}
    >
      <div
        className="h-full w-3/7 z-4 bg-base-200 float-right"
        style={{
          transform: isOpen ? "" : "translateX(100%)",
          transition: "all 0.2s",
        }}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex coll gap-2 h-full *:px-6 overflow-y-auto">
          <div className="mb-8 mt-12 flex aictr gap-6">
            <div className="btn btn-primary pointer-events-none w-16 h-16">
              <Icon name="people" className="text-4xl" />
            </div>
            <div>
              <h3 className="font-bold text-2xl">Create a new user</h3>
              <div className="text-md ">Add a new user to the system</div>
            </div>
          </div>

          <div className="flex coll gap-4">
            {Form.Component}
            <div className="w-full">
              <label className="block text-sm py-2">Gender</label>
              <SelectOptions
                options={[
                  { name: "Male", value: "MALE" },
                  { name: "Female", value: "FEMALE" },
                ]}
                disableSearch
                defaultValue="MALE"
                state={genderState}
              />
            </div>
            <div className="w-full">
              <label className="block text-sm py-2">Account Role</label>
              <SelectOptions
                options={[
                  {
                    name: "Administrator",
                    value: "68dcec96ab506cfea0d7f52e",
                    sub: "ADMIN",
                  },
                ]}
                state={roleState}
                defaultValue="68dcec96ab506cfea0d7f52e"
              />
            </div>
          </div>

          <div className="w-full py-4 my-4 min-h-1/6">
            <Button
              onClick={submitForm}
              className="btn-primary w-full py-3"
              loading={Form.loading}
            >
              Submit
            </Button>
          </div>
        </div>
      </div>
    </div>
  );

  return { Component, open };
}
