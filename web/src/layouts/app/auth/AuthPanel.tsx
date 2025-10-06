import LoginFormPanel from "@components/panels/auth/LoginFormPanel";
import BrandingColumn from "@components/panels/auth/BrandingColumn";
import ToggleTheme from "@components/panels/auth/ToggleTheme";

export default function AuthorizationPanel() {
  return (
    <div className="w-full h-full bg-base-200">
      <div
        className="flex h-full *:h-full *:flex *:aictr rounded-field overflow-hidden"
        style={{
          // backgroundImage: `url("${url}")`,
          backgroundSize: "contain",
          backgroundPositionX: "right",
        }}
      >
        <div className="flex-1 px-16 py-16 bg-base-100">
          <BrandingColumn />
        </div>
        <div className="flex-1 flex coll aictr jcctr gap-8 p-16">
          <LoginFormPanel />
          <ToggleTheme />
        </div>
      </div>
    </div>
  );
}
