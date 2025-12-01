import { Icon } from "@components/icons/google";

import type { T_ReagentInfo } from "@services/data/reagents/type";
import UserDisplay from "./user-info";
import { format } from "@utils/date";

const baseClass =
  "card bg-base-100 shadow-xl hover:shadow-2xl transition-shadow border border-base-300 text-left text-base-content";

interface ReagentCardProps {
  reagent?: T_ReagentInfo | null;
}

export default function ReagentCard({ reagent }: ReagentCardProps) {
  const formatDate = (dateString: string) => {
    return format(new Date(dateString), "MMM d, yyyy");
  };

  const formatDateTime = (dateString: string) => {
    return format(new Date(dateString), "MMM d, yyyy, hh:mm a");
  };

  const isExpired = () => {
    if (!reagent) return false;
    return new Date(reagent.expirationDate) < new Date();
  };

  const isExpiringSoon = () => {
    if (!reagent) return false;

    const thirtyDaysFromNow = new Date();
    thirtyDaysFromNow.setDate(thirtyDaysFromNow.getDate() + 30);
    const expirationDate = new Date(reagent.expirationDate);
    return expirationDate <= thirtyDaysFromNow && expirationDate > new Date();
  };

  const getExpirationBadge = () => {
    if (isExpired()) {
      return (
        <div className="badge badge-error gap-1">
          <Icon name="error" />
          Expired
        </div>
      );
    }
    if (isExpiringSoon()) {
      return (
        <div className="badge badge-warning gap-1">
          <Icon name="warning" />
          Expiring Soon
        </div>
      );
    }
    return (
      <div className="badge badge-success gap-1">
        <Icon name="check_circle" />
        Valid
      </div>
    );
  };

  if (!reagent) {
    return <div className={baseClass}></div>;
  }

  return (
    <div className={baseClass}>
      <div className="card-body bg-base-200 rounded-t-2xl p-4">
        <div className="flex items-center justify-between gap-8">
          <div className="flex-1">
            <h3 className=" card-title text-lg mb-1">
              [{reagent.reagentCode}] {reagent.name}
            </h3>
            <div className="text-sm">{<div className="text-sm">{reagent.description}</div>}</div>
          </div>

          <div className="alert">
            <Icon name="calendar_today" />
            <div>
              <h4>Expiration Date</h4>
              <div className="text-sm">{formatDate(reagent.expirationDate)}</div>
            </div>
          </div>
        </div>
      </div>

      <div className="card-body">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="flex items-start gap-3">
            <div className="avatar placeholder">
              <div className="bg-base-200 rounded-lg p-3">
                <Icon name="factory" />
              </div>
            </div>
            <div className="flex-1">
              <div className="text-xs">Manufacturer</div>
              <div className="text-sm">{reagent.manufacturer?.manufacturer || "N/A"}</div>
            </div>
          </div>

          <div className="flex items-start gap-3">
            <div className="avatar placeholder">
              <div className="bg-base-200  rounded-lg p-3">
                <Icon name="store" />
              </div>
            </div>
            <div className="flex-1">
              <div className="text-xs">Vendor</div>
              <div className="text-sm">{reagent.vendor.vendorName}</div>
            </div>
          </div>

          <div className="flex items-start gap-3">
            <div className="avatar placeholder">
              <div className="bg-base-200  rounded-lg p-3">
                <Icon name="tag" />
              </div>
            </div>
            <div className="flex-1">
              <div className="text-xs">Catalog Number</div>
              <div className="text-sm">{reagent.catalogNumber?.catalogNumber || "N/A"}</div>
            </div>
          </div>

          <div className="flex items-start gap-3">
            <div className="avatar placeholder">
              <div className="bg-base-200  rounded-lg p-3">
                <Icon name="numbers" />
              </div>
            </div>
            <div className="flex-1">
              <div className="text-xs">Lot Number</div>
              <div className="text-sm">{reagent.lotNumber?.lotNumber || "N/A"}</div>
            </div>
          </div>
        </div>

        <div className="divider my-2"></div>
        <div className="space-y-2">
          {reagent.createdBy && (
            <div className="flex items-center justify-between text-sm">
              <span>Created by:</span>
              <UserDisplay id={reagent.createdBy} showIcon={false} className="font-medium" />
            </div>
          )}
          {reagent.updatedBy && (
            <div className="flex items-center justify-between text-sm">
              <span>Last updated by:</span>
              <UserDisplay id={reagent.updatedBy} showIcon={false} className="font-medium" />
            </div>
          )}
          <div className="flex items-center justify-between text-xs">
            <div className="flex items-center gap-1">
              <Icon name="schedule" />
              <span>Updated: {formatDateTime(reagent.updatedAt)}</span>
            </div>

            {getExpirationBadge()}
          </div>
        </div>
      </div>
    </div>
  );
}
