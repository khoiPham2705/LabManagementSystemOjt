import { Icon } from "@components/icons/google";
import { useAppData } from "@services/data/context";

interface UserDisplayProps {
  id?: string | null;
  showIcon?: boolean;
  iconName?: string;
  fallbackText?: string;
  className?: string;
  label?: string;
  textOnly?: boolean;
}

export default function UserDisplay({
  id: userId = "",
  showIcon = true,
  iconName = "person",
  fallbackText = "System",
  className = "inline-flex",
  label = "",
  textOnly,
}: UserDisplayProps) {
  const { auth } = useAppData();
  const user = auth.getUserCached(userId ?? "");

  const d = user?.fullName || fallbackText;

  if (textOnly) {
    return (
      <span className={className}>
        {label}
        {d}
      </span>
    );
  }

  return (
    <div className={`badge badge-neutral rounded-sm gap-2 ${className}`}>
      {label}
      {showIcon && <Icon name={iconName} />}
      <span>{d}</span>
    </div>
  );
}
