import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

export default function UserInfoActions() {
  return (
    <div className="m-2 bg-base-content/9 rounded-xl user-actions overflow-hidden">
      <div className="px-4 py-4 info">
        <div className="flex aictr gap-4 spbtw">
          <div className="text">
            <div>harrykotlin@example.email.com</div>
            <div className="text-xs">Administrator</div>
          </div>
          <Icon name="account_circle" size={30} />
        </div>
      </div>

      <div className="border-b-1 border-base-content/20 mini-hidden"></div>

      <div className="*:py-3 *:rounded-none *:gap-4">
        <Button className="w-full btn-ghost">
          <div className="text">Settings & Preferences</div>
          <Icon name="settings" />
        </Button>
        <Button className="w-full btn-error btn-soft">
          <div className="text">Sign out</div>
          <Icon name="logout" />
        </Button>
      </div>
    </div>
  );
}
