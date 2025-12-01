import { Button } from "@components/shared/buttons";
import { Select } from "@components/shared/selects";
import { useToaster } from "@components/toaster";
import { useAppData } from "@services/data/context";
import type { T_Instrument } from "@services/data/warehouse/type";
import { parseErrorMessage } from "@utils/parsers";
import { useRouteData } from "@utils/routes";
import { useEffect, useState } from "react";

export function InstrumentStatusBadge({ item }: { item: T_Instrument }) {
  const { warehouse } = useAppData();
  const toaster = useToaster();

  let route: ReturnType<typeof useRouteData>;
  try {
    route = useRouteData();
  } catch {}

  const [loading, setLoading] = useState(false);

  const [status, setStatus] = useState("");
  const [reason, setReason] = useState("");
  const [error, setError] = useState("");

  let className = "btn btn-sm btn-neutral block m-auto min-w-20";
  let label = item.status;
  const normalized = label.trim().toLowerCase();

  useEffect(() => {
    setStatus(item.status);
  }, [item]);

  switch (normalized) {
    case "ready":
      className += " btn-success! text-success-content";
      break;

    case "down":
    case "maintainance":
      className += " btn-warning! text-warning-content!";
      break;

    case "in-use":
    case "inactive":
      className += " btn-neutral! text-neutral-content";
      break;

    default:
      className += " btn-primary! btn-soft text-base-content";
      break;
  }

  const modalId = "MODAL-" + item.instrumentCode;

  function toggle() {
    (document.getElementById(modalId) as any)?.showModal();
  }

  function close() {
    (document.getElementById(modalId) as any)?.close();
  }

  async function save() {
    try {
      setLoading(true);
      setError("");
      const data = await warehouse.changeInstrumentMode(item.id, {
        mode: status,
        reason,
      });

      item.status = data.status;
      setStatus(data.status);

      route?.loadData(true);
      toaster.success("Instrument mode updated!");

      close();
    } catch (err) {
      const msgErr = parseErrorMessage(err);
      setError(msgErr);
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <button className={className + " status-badge"} onClick={toggle}>
        {label}
      </button>
      <dialog id={modalId} className="modal">
        <div className="modal-box w-5/12 max-w-5xl p-8">
          <div className="text-left mb-4 w-full">
            Change instrument mode for
            <div className="flex aictr">
              <h1 className="font-bold text-lg flex-1">
                [{item.instrumentCode}] {item.name}
              </h1>

              <button className={className + " pointer-events-none"} onClick={toggle}>
                {label}
              </button>
            </div>
          </div>

          <div className="w-full p-4 bg-base-200 rounded-box">
            <Select
              className="w-64!"
              label="New status: "
              disableSearch
              options={[
                { value: "Ready", name: "Ready" },
                { value: "Inactive", name: "Inactive" },
                { value: "Maintainance", name: "Maintainance" },
                { value: "In-use", name: "In-use" },
              ].filter((c) => c.value !== label)}
              value={status}
              onValue={(v) => setStatus(v)}
            />

            <textarea
              className="textarea w-full max-h-[50vh] bg-transparent"
              placeholder="Mode change reason"
              onChange={(e) => setReason(e.target.value)}
            >
              {reason}
            </textarea>
          </div>

          {!error || <div className="alert alert-error my-4">{error}</div>}

          <div className="modal-action">
            <Button className="btn btn-success" onClick={save} loading={loading}>
              Save
            </Button>
            <form method="dialog">
              {/* if there is a button, it will close the modal */}
              <button className="btn">Close</button>
            </form>
          </div>
        </div>
      </dialog>
    </>
  );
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
