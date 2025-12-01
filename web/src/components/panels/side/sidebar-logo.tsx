import { Icon } from "@components/icons/google";
import { DynamicTextLogo } from "@components/shared/logos";

export default function SidebarLogos() {
  return (
    <div className="py-5 px-2 main-logo">
      <div className="flex gap-2">
        <Icon name="biotech" size={40} className="-ml-2" />
        <DynamicTextLogo width={90} />
      </div>
      <div className="text-sm text-base-content/60">Laboratory Management System</div>
    </div>
  );
}
