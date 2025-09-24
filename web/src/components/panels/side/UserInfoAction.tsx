import { Icon } from "@components/icons/google";
import { Button } from "@components/shared/buttons";

export default function UserInfoActions() {
  return (
    <div className="m-2 bg-base-300/30 rounded-xl user-actions overflow-hidden">
      <div className="px-4 py-4 info">
        <div className="flex aictr gap-4">
          <div>
            <Icon name="account_circle" size={30} />
          </div>
          <div>
            <div>harrykotlin@example.email.com</div>
            <div className="text-xs">Administrator</div>
          </div>
        </div>
      </div>

      <div className="border-b-1 border-white/10 mini-hidden"></div>

      <div className="*:py-3 *:rounded-none *:gap-4">
        <Button className="w-full btn-ghost">
          <Icon name="settings" />
          <div className="side-text">Settings & Preferences</div>
        </Button>
        <Button className="w-full btn-error btn-soft">
          <Icon name="logout" />
          <div className="side-text">Sign out</div>
        </Button>
      </div>
    </div>
  );
}
