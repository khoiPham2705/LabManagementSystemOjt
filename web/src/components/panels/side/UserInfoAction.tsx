import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";
import { useToaster } from "@components/toaster";

import { useAppData } from "@services/data/context";
import SettingsSlidePanel from "../slide-panels/SettingsSlidePanel";

import useNav from "@hooks/useNav";

import { SlidePanelWrapper, useSlideProps } from "@utils/slide-panel/context";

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
    <div className="m-2 bg-base-100 rounded-field user-actions overflow-hidden">
      <div className="px-4 py-4 info">
        <div className="flex aictr gap-4 spbtw">
          <div className="text">
            <div>{fullName}</div>
            <div className="text-xs">{email}</div>
          </div>
          <Icon name="account_circle" size={30} />
        </div>
      </div>

      <div className="border-b-1 border-base-content/20 mini-hidden"></div>

      <div className="*:py-3 *:rounded-none *:gap-4">
        <ToggleSettings />
        <Button className="w-full btn-error btn-soft" onClick={logout}>
          <div className="text">Sign out</div>
          <Icon name="logout" />
        </Button>
      </div>
    </div>
  );
}

function ToggleSettings() {
  const slideP = useSlideProps();

  return (
    <>
      <Button className="w-full btn-ghost" onClick={slideP.open}>
        <div className="text">Settings & Preferences</div>
        <Icon name="settings" />
      </Button>
      <SlidePanelWrapper controller={slideP} defaultWidth="70%">
        <SettingsSlidePanel />
      </SlidePanelWrapper>
    </>
  );
}
