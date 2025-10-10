import { useEffect, useState } from "react";

type T_StatusProps = {
  name?: string;
};

export default function ServiceStatusCard(props: T_StatusProps) {
  const { name = "Unnamed Service" } = props;

  return (
    <div className="utility-card">
      <div className="p-4 flex coll h-full">
        <div>
          <div className="flex aictr gap-3 text-lg font-medium">
            <div className="flex-1">{name}</div>
            <div className="badge">
              <span className="status status-lg status-success"></span>
              <span className="text-xs text-success">Online</span>
            </div>
          </div>
          <div className="text-sm">Uptime: 1d 3h 28m</div>
        </div>

        <div className="flex-1 min-h-8"></div>

        <div className="flex gap-8">
          <Status />
          <RequestCount />
        </div>
      </div>
    </div>
  );
}

function Status() {
  const L = [70, 120];

  const [s, setS] = useState(0);

  function refreshLatency() {
    const Q = Math.round(Math.random() * 300);
    setS(Q);
  }

  useEffect(() => {
    refreshLatency();
  }, []);

  let color = "";
  if (s > L[1]) {
    color = "status-error";
  } else if (s > L[0]) {
    color = "status-warning";
  } else {
    color = "status-success";
  }

  return (
    <div className="h-9 flex coll spbtw">
      <sub>Latency</sub>
      <div>
        <span className={`status status-lg ${color} mr-2`}></span>
        <span className="text-sm">{s}ms</span>
      </div>
    </div>
  );
}

function RequestCount() {
  return (
    <div className="h-9 flex coll spbtw">
      <sub>Request/Success</sub>
      <div className="text-sm">
        <span>310/310</span>
        <span> (100%)</span>
      </div>
    </div>
  );
}
