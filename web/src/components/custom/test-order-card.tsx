import React from "react";
// Placeholder imports - replace with your actual component paths
import { Icon } from "@components/icons/google";
import UserDisplay from "./user-info";

import type { T_TestOrderDetails } from "@services/data/test-orders/type";
import { format } from "@utils/date";
import { TestOrderStatusBadge } from "./status-badge";

interface TestOrderCardProps {
  order: T_TestOrderDetails;
  onClick?: (orderId: string) => void;
}

export default function TestOrderCard({ order, onClick }: TestOrderCardProps) {
  const formatDate = (dateString: string) => {
    return format(dateString, "EEE, MMM dd, yyyy");
  };

  const getGenderIcon = (gender: string) => {
    const genderLower = gender.toLowerCase();
    if (genderLower === "male" || genderLower === "m") return "male";
    if (genderLower === "female" || genderLower === "f") return "female";
    return "person";
  };

  return (
    <div
      className="card bg-base-200 border border-base-content/30 cursor-pointer"
      onClick={() => onClick?.(order.id)}
    >
      <div className="card-body p-4">
        <div className="flex items-start justify-between gap-2 mb-2">
          <div className="flex-1 min-w-0">
            <h3 className="font-semibold text-base truncate">{order.patientName}</h3>
            <p className="text-xs opacity-60">Order: {order.orderCode}</p>
          </div>
          <TestOrderStatusBadge status={order.status} />
        </div>

        <div className="flex items-center gap-4 text-sm">
          <div className="flex items-center gap-1">
            <Icon name={getGenderIcon(order.gender)} />
            <span>{order.age}y</span>
          </div>
          <div className="flex items-center gap-1 opacity-70">
            <Icon name="calendar_today" />
            <span>{formatDate(order.createdAt)}</span>
          </div>
          {order.testResultIds.length > 0 && (
            <div className="flex items-center gap-1 opacity-70">
              <Icon name="science" />
              <span>
                {order.testResultIds.length} result{order.testResultIds.length !== 1 ? "s" : ""}
              </span>
            </div>
          )}
        </div>

        {order.testTypes.length > 0 && (
          <div className="flex flex-wrap gap-1 mt-2">
            {order.testTypes.slice(0, 3).map((test, index) => (
              <div key={index} className="badge badge-sm badge-primary">
                {test}
              </div>
            ))}
            {order.testTypes.length > 3 && (
              <div className="badge badge-sm badge-soft">+{order.testTypes.length - 3} more</div>
            )}
          </div>
        )}

        <div className="flex items-center justify-between mt-2 pt-2 border-t border-base-300 text-xs opacity-60">
          <UserDisplay id={order.createdBy} showIcon={false} className="text-xs" />
          {order.comments.length > 0 && (
            <div className="flex items-center gap-1">
              <Icon name="comment" />
              <span>{order.comments.length}</span>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
