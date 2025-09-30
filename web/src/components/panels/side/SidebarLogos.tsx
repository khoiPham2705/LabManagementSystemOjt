import { DynamicTextLogo } from "@components/shared/logos";

export default function SidebarLogos() {
  return (
    <>
      <div className="py-5 px-2 flex aictr spbtw">
        <div>
          <DynamicTextLogo width={160} />
          <div className="text-sm text-base-content/60">Laboratory Management System</div>
        </div>
      </div>
    </>
  );
}
