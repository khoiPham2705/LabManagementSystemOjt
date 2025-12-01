import { Icon } from "@components/icons/google";

import type { T_InstrumentConfig } from "@services/data/warehouse/type";
import UserDisplay from "./user-info";

interface InstrumentCardProps {
  config?: T_InstrumentConfig | null;
}

export default function ConfigCard({ config: config }: InstrumentCardProps) {
  const formatDateTime = (dateString: string) => {
    return new Date(dateString).toLocaleString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  if (!config) {
    return "";
  }

  return (
    <div className="card bg-base-100 shadow-xl transition-shadow border border-base-300 text-base-content text-left">
      <div className="card-body bg-base-200 rounded-t-2xl p-4">
        <h4 className="">Configuration: {config.configCode}</h4>
        <h2 className="text-xl font-bold">{config.name}</h2>
      </div>

      <div className="card-body space-y-2">
        <div className="flex aictr gap-2">
          <Icon name="description" />
          <div>
            <h4 className="font-bold opacity-75">Description</h4>
            <div className="text-sm text-base-content">{config.description}</div>
          </div>
        </div>

        <div>
          <div className="alert shadow-lg">
            <Icon name="settings" />
            <div className="flex-1">
              <code className="text-sm font-mono">Value: {config.value}</code>
            </div>
          </div>
        </div>

        <div className="divider my-2"></div>
        <div className="space-y-2">
          {config.createdBy && (
            <div className="flex aictr spbtw text-sm">
              <span className="">Created by:</span>
              <UserDisplay id={config.createdBy} showIcon={false} className="font-medium" />
            </div>
          )}
          <div className="flex aictr spbtw text-xs">
            <div className="flex aictr gap-1">
              <Icon name="schedule" />
              <span>Created: {formatDateTime(config.createdAt)}</span>
            </div>
          </div>

          {config.updatedBy && (
            <>
              <div className="flex aictr spbtw text-sm">
                <span className="">Last updated by:</span>
                <UserDisplay id={config.updatedBy} showIcon={false} className="font-medium" />
              </div>
              <div className="flex aictr spbtw text-xs">
                <div className="flex aictr gap-1">
                  <Icon name="update" />
                  <span>Updated: {formatDateTime(config.updatedAt)}</span>
                </div>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
