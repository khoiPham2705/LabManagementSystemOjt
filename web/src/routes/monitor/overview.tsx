import { Icon } from "@components/icons/google";
import ServiceStatusCard from "@components/panels/monitor/service-status-card";

const services = [
  { name: "I&A Management" },
  { name: "Patient Data" },
  { name: "Test Order" },
  { name: "Instruments" },
  { name: "Warehouse" },
];

export function OverviewPanel() {
  return (
    <div className="content-wrapper">
      <div className="flex coll m-4 p-4 rounded-field bg-base-content/3 h-1/2">
        <div className="text-xl my-3 flex aictr gap-3">
          <div className="w-2 h-6 bg-base-content rounded-field"></div>
          <div className="flex-1">Service Overview (5 services)</div>
        </div>

        <hr className="mb-2 border-base-300" />

        <div className="grid grid-rows-2 grid-cols-3 gap-4 flex-1">
          {services.map((s) => (
            <ServiceStatusCard name={s.name} />
          ))}
        </div>
      </div>

      <div className="p-4"></div>
    </div>
  );
}
