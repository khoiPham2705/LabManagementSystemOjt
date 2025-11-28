import { useRef, useState, useEffect } from "react";

import { Icon } from "@components/icons/google";
import UserDisplay from "./user-info";
import { format } from "@utils/date";
// Placeholder imports - replace with your actual component paths

type LogEntry = {
  previous: string | null;
  newMode: string;
  reason: string;
  user: string | null;
  time: string;
  [key: string]: any; // Allow additional properties
};

interface LogDetailsProps {
  log: LogEntry;
  className?: string;
}

export default function LogDetails({ log, className = "" }: LogDetailsProps) {
  const modalRef = useRef<HTMLDialogElement>(null);

  const formatDateTime = (dateString: string) => {
    return format(dateString, "MMM dd, yyyy, hh:mm:ss aa");
  };

  const handleOpenModal = () => {
    const modal = modalRef.current;
    modal?.showModal();
  };

  return (
    <>
      <div className={`${className}`}>
        <div className="text-sm space-y-1">
          <div className="font-semibold">
            {formatDateTime(log.time)} <UserDisplay id={log.user} textOnly label=" by " />
          </div>
          <div className="space-x-2">
            <span className="badge badge-sm badge-info badge-soft">
              {log.previous ?? "No State"}
            </span>
            <span>to</span>
            <span className="badge badge-sm badge-primary">{log.newMode}</span>
            <span>•</span>
            <span className="link link-hover" onClick={handleOpenModal}>
              View details
            </span>
          </div>
        </div>
      </div>

      <dialog className="modal" ref={modalRef}>
        <div className="modal-box max-w-2xl">
          <form method="dialog">
            <button className="btn btn-sm btn-circle btn-ghost absolute right-2 top-2">
              <Icon name="close" />
            </button>
          </form>

          <h3 className="font-bold text-lg mb-4 flex items-center gap-2">
            <Icon name="info" />
            Log Details
          </h3>

          <div className="space-y-4">
            {/* Mode Change */}
            <div className="card bg-base-200">
              <div className="card-body p-4 flex-row spbtw">
                <h4 className="font-semibold mb-2 flex items-center gap-2">
                  <Icon name="swap_horiz" />
                  Mode Change
                </h4>
                <div className="flex items-center gap-3">
                  <div className="badge badge-lg badge-info badge-soft">
                    {log.previous ?? "No State"}
                  </div>
                  <Icon name="arrow_forward" />
                  <div className="badge badge-lg badge-primary">{log.newMode}</div>
                </div>
              </div>
            </div>

            {/* Reason */}
            {log.reason && (
              <div className="card bg-base-200">
                <div className="card-body p-4">
                  <h4 className="font-semibold mb-2 flex items-center gap-2">
                    <Icon name="description" />
                    Reason
                  </h4>
                  <div className="text-sm">
                    <pre className="whitespace-pre-line">{log.reason}</pre>
                  </div>
                </div>
              </div>
            )}

            {/* User & Time */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="card bg-base-200">
                <div className="card-body p-4">
                  <h4 className="font-semibold mb-2 flex items-center gap-2">
                    <Icon name="person" />
                    User
                  </h4>
                  <UserDisplay id={log.user} showIcon={false} />
                </div>
              </div>

              <div className="card bg-base-200">
                <div className="card-body p-4">
                  <h4 className="font-semibold mb-2 flex items-center gap-2">
                    <Icon name="schedule" />
                    Timestamp
                  </h4>
                  <div className="text-sm">{formatDateTime(log.time)}</div>
                </div>
              </div>
            </div>
          </div>

          <div className="modal-action">
            <form method="dialog">
              <button className="btn btn-primary">Close</button>
            </form>
          </div>
        </div>
        <form method="dialog" className="modal-backdrop">
          <button>close</button>
        </form>
      </dialog>
    </>
  );
}
