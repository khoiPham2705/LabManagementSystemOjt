type Status = string;

export function InstrumentStatusBadge({ status }: { status: Status }) {
  const normalized = status.trim().toLowerCase();

  let className = "badge block m-auto min-w-20";
  let label = status;

  switch (normalized) {
    case "ready":
      className += " badge-success text-success-content";
      break;

    case "down":
    case "maintenance":
      className += " badge-error text-error-content";
      break;

    case "not ready":
    case "inactive":
      className += " badge-accent text-accent-content";
      break;

    default:
      className += " badge-primary badge-soft text-base-content";
      break;
  }

  return <span className={className}>{label}</span>;
}

export function TestOrderStatusBadge(props: { status: string }) {
  const statusColors: Record<string, string> = {
    Completed: "badge-success",
    Pending: "badge-warning",
    Reviewed: "badge-info",
  };

  const color = statusColors[props.status] ?? "badge-neutral";
  return <span className={`badge ${color}`}>{props.status}</span>;
}
