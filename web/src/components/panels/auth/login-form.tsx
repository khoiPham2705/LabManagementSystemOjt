import { useFormFields } from "@components/shared/forms";
import { useToaster } from "@components/toaster";
import { Button } from "@components/shared/buttons";
import { Icon } from "@components/icons/google";

import { useAppData } from "@services/data/context";

import { validateEmail } from "@utils/validators";
import { AxiosError } from "axios";

const fieldValue = {
  email: "",
  password: "",
};

export default function LoginFormPanel() {
  const { auth } = useAppData();
  const toaster = useToaster();

  const Form = useFormFields({
    fields: fieldValue,
    options: {
      email: {
        icon: "email",
        label: "Email",
        placeholder: "Ex: admin@gmail.com",
        validators: [validateEmail],
      },

      password: {
        label: "Password",
        icon: "password",
        type: "password",
        placeholder: "Ex: P@ssw0rd!",
      },
    },
    async onSubmitAsync({ state: value }) {
      const { email, password } = value;

      try {
        const user = await auth.login(email.value, password.value);
        toaster.success(`Signed in as ${user.fullName} (Email: ${user.email})`);
      } catch (err: any) {
        let code = " error_unknown";

        if ("message" in err) {
          code = err.message?.toString();
        }

        if (err instanceof AxiosError) {
          code = "Reason: " + err.response?.data.message;
        }

        const message = `An error occured trying to let you in! (${code})`;
        toaster.error(message);
      }
    },
  });

  return (
    <div className="w-full p-12 pt-24 flex coll gap-8 rounded-field bg-base-300">
      <div className="flex aictr spbtw">
        <div>
          <div className="text-4xl font-bold">SIGN IN</div>
          <div className="text-base-content/60">to Laboratory Management System</div>
        </div>

        <Icon name="waving_hand" className="animate-waving" size="4rem" />
      </div>

      <div className="flex coll gap-8 pt-8 border-t-1 border-base-300">
        {Form.Component}
        <Button
          className="py-3 btn-primary btn-soft"
          loadingPlaceholder="Checking your credential . . ."
          loading={Form.loading}
          onClick={Form.submit}
        >
          Let me in!
        </Button>

        <div className="tactr">
          <span>Forgot your password? </span>
          <span className="link">Reset your password</span>
        </div>
      </div>
    </div>
  );
}
