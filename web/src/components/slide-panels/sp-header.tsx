import { Icon } from "@components/icons/google";

export default function SlidePanelHeader({
  icon,
  title,
  description,
}: Record<"icon" | "title" | "description", string>) {
  return (
    <div className="flex aictr gap-4 p-5 bg-base-200 shadow-md sticky top-0 z-10">
      <div className="btn btn-lg w-14! h-14! btn-primary btn-active">
        <Icon name={icon} />
      </div>
      <div>
        <div className="text-xl">{title}</div>
        <div className="text-sm text-base-content/60">{description}</div>
      </div>
    </div>
  );
}
