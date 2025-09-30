import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import { useToaster } from "@components/toaster";

import useNav from "@hooks/useNav";

import { useAppData } from "@services/data/context";

function SigningOut() {
  return (
    <div>
      <span className="loading loading-spinner mr-4"></span>
      Signing you out . . .
    </div>
  );
}

function ErrorToast({ error }: { error: any }) {
  return (
    <div>
      <div>An error occured while signing out!</div>
      <sub>{error?.message}</sub>
    </div>
  );
}

export default function UserInfoActions() {
  const toaster = useToaster();
  const navigate = useNav();

  const { auth } = useAppData();

  let email = "...",
    fullName = "Loading user info";

  if (auth.user) {
    email = auth.user.email;
    fullName = auth.user.fullName;
  }

  async function logout() {
    const res = confirm("Are you sure you want to logout?");

    if (!res) {
      return;
    }

    toaster.open({ content: <SigningOut />, icon: "", duration: 1e6 });

    try {
      await auth.logout();
      toaster.success("Logged out!");
    } catch (err: any) {
      toaster.error(<ErrorToast error={err} />, 5000);
    }
  }

  function nav(path: string) {
    return () => navigate(path);
  }

  return (
    <div className="m-2 bg-base-100 rounded-xl user-actions overflow-hidden">
      <div className="px-4 py-4 info">
        <div className="flex aictr gap-4 spbtw">
          <div className="text">
            <div>{email}</div>
            <div className="text-xs">{fullName}</div>
          </div>
          <Icon name="account_circle" size={30} />
        </div>
      </div>

      <div className="border-b-1 border-base-content/20 mini-hidden"></div>

      <div className="*:py-3 *:rounded-none *:gap-4">
        <Button className="w-full btn-ghost" onClick={nav("/settings")}>
          <div className="text">Settings & Preferences</div>
          <Icon name="settings" />
        </Button>
        <Button className="w-full btn-error btn-soft" onClick={logout}>
          <div className="text">Sign out</div>
          <Icon name="logout" />
        </Button>
      </div>
    </div>
  );
}
