import { Icon } from "@components/icons/google";

import { format } from "@utils/date";

import type { T_Instrument } from "@services/data/warehouse/type";

import UserDisplay from "./user-info";

interface InstrumentCardProps {
  instrument: T_Instrument;
  onClick?: (instrumentId: string) => void;
  onEdit?: (instrumentId: string) => void;
  onViewLogs?: (instrumentId: string) => void;
}

export default function InstrumentCard({
  instrument,
  onClick,
  onEdit,
  onViewLogs,
}: InstrumentCardProps) {
  const formatDate = (dateString: string) => {
    return format(new Date(dateString), "MMM d, yyyy");
  };

  const formatDateTime = (dateString: string) => {
    return format(new Date(dateString), "MMM d, yyyy, hh:mm a");
  };

  const getStatusColor = (status: string) => {
    const statusLower = status.toLowerCase();
    if (statusLower === "ready" || statusLower === "operational") {
      return "badge-success";
    }
    if (statusLower === "maintenance" || statusLower === "offline") {
      return "badge-warning";
    }
    if (statusLower === "error" || statusLower === "failed") {
      return "badge-error";
    }
    if (statusLower === "running" || statusLower === "active") {
      return "badge-info";
    }
    return "badge-ghost";
  };

  const handleEdit = (e: React.MouseEvent) => {
    e.stopPropagation();
    onEdit?.(instrument.id);
  };

  const handleViewLogs = (e: React.MouseEvent) => {
    e.stopPropagation();
    onViewLogs?.(instrument.id);
  };

  return (
    <div
      className="card bg-base-100 border border-base-300 hover:shadow-md transition-all cursor-pointer"
      onClick={() => onClick?.(instrument.id)}
    >
      <div className="card-body p-4">
        <div className="flex items-start justify-between gap-2 mb-2">
          <div className="flex-1 min-w-0">
            <h3 className="font-semibold text-base truncate">{instrument.name}</h3>
            <p className="text-xs opacity-60">Code: {instrument.instrumentCode}</p>
          </div>
          <div className={`badge badge-sm ${getStatusColor(instrument.status)}`}>
            {instrument.status}
          </div>
        </div>

        <div className="flex items-center gap-4 text-sm flex-wrap">
          {instrument.reagents.length > 0 && (
            <div className="flex items-center gap-1 opacity-70">
              <Icon name="science" />
              <span>
                {instrument.reagents.length} reagent{instrument.reagents.length !== 1 ? "s" : ""}
              </span>
            </div>
          )}
          {instrument.configurations.length > 0 && (
            <div className="flex items-center gap-1 opacity-70">
              <Icon name="settings" />
              <span>
                {instrument.configurations.length} config
                {instrument.configurations.length !== 1 ? "s" : ""}
              </span>
            </div>
          )}
          <div className="flex items-center gap-1 opacity-70">
            <Icon name="calendar_today" />
            <span>{formatDate(instrument.createdAt)}</span>
          </div>
        </div>

        {instrument.lastModeChange && (
          <div className="mt-2 p-2 bg-base-200 rounded-lg">
            <div className="flex items-center gap-2 text-xs mb-1">
              <Icon name="history" />
              <span className="font-semibold">Last Change:</span>
            </div>
            <div className="text-xs pl-6">
              {instrument.lastModeChange.previous && (
                <span className="opacity-70">{instrument.lastModeChange.previous} → </span>
              )}
              <span className="font-semibold">{instrument.lastModeChange.newMode}</span>
              {instrument.lastModeChange.reason && (
                <span className="opacity-70 line-clamp-3">
                  {" "}
                  • {instrument.lastModeChange.reason}
                </span>
              )}
            </div>
            <div className="text-xs pl-6 opacity-60 mt-1">
              {formatDateTime(instrument.lastModeChange.time)}
              {instrument.lastModeChange.user && (
                <>
                  <UserDisplay
                    id={instrument.lastModeChange.user}
                    showIcon={false}
                    className="inline"
                    label={" by "}
                  />
                </>
              )}
            </div>
          </div>
        )}

        <div className="flex items-center justify-between mt-2 pt-2 border-t border-base-300">
          <div className="text-xs opacity-60">
            {instrument.updatedBy ? (
              <UserDisplay id={instrument.updatedBy} showIcon={false} />
            ) : (
              <span>No updates</span>
            )}
          </div>

          {(onEdit || onViewLogs) && (
            <div className="flex items-center gap-2">
              {onViewLogs && (
                <button onClick={handleViewLogs} className="btn btn-xs btn-ghost gap-1">
                  <Icon name="description" />
                  Logs
                </button>
              )}
              {onEdit && (
                <button onClick={handleEdit} className="btn btn-xs btn-ghost gap-1">
                  <Icon name="edit" />
                  Edit
                </button>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
