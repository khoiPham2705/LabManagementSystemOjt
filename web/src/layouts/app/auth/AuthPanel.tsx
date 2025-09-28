import LoginFormPanel from "@components/panels/auth/LoginFormPanel";
import BrandingColumn from "@components/panels/auth/BrandingColumn";

const url = "/preview/auth_bg.png";

export default function AuthorizationPanel() {
  return (
    <div className="w-full h-full p-4 bg-base-100">
      <div
        className="flex h-full *:h-full *:flex *:aictr rounded-2xl overflow-hidden"
        style={{
          backgroundImage: `url("${url}")`,
          backgroundSize: "contain",
          backgroundPositionX: "right",
        }}
      >
        <div className="flex-1 px-16 py-16 bg-base-100/90">
          <BrandingColumn />
        </div>
        <div className="flex-1 flex aictr jcctr p-16">
          <LoginFormPanel />
        </div>
      </div>
    </div>
  );
}
