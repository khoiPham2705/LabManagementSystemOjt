import { useAppData } from "@services/data/context";
import type { T_TestResultDetails } from "@services/data/test-orders/type";
import { format } from "@utils/date";
import UserDisplay from "./user-info";

const sub = "text-sm opacity-65";

function getRefRange(str: string): [number, number] {
  try {
    const [_min, _max] = str.split("-");

    return [parseFloat(_min) ?? -Infinity, parseFloat(_max) ?? Infinity];
  } catch {
    return [-Infinity, Infinity];
  }
}

function Interpretation({ results }: { results: T_TestResultDetails }) {
  const [vMin, vMax] = getRefRange(results.referenceRange);
  const value = parseFloat(results.value);

  if (!value) {
    return <div className="badge-neutral">-</div>;
  }

  if (value < vMin) {
    return <div className="badge-error">Low</div>;
  }

  if (value > vMax) {
    return <div className="badge-error">High</div>;
  }

  return <div className="badge-success">Normal</div>;
}

export default function TestResultsDisplay(props: {
  results: T_TestResultDetails;
  name?: string;
  description?: string;
}) {
  const { results, name = "Unnamed test", description = "No description provided" } = props;

  return (
    <div className="p-6 shadow-sm rounded-box my-2 *:gap-1 *:flex *:coll flex aictr gap-4 hover:bg-base-200 transition-all *:border-r-1 *:border-base-300">
      <div className="w-24">
        <div className={sub}>Test type</div>
        <div className="badge badge-lg badge-info rounded-md">{results.testType}</div>
      </div>

      <div className="flex-1">
        <div>{name}</div>
        <div className="opacity-65 text-sm">{description}</div>
      </div>

      <div className="w-40">
        <div className={sub}>Value</div>

        <div className="flex gap-4 aictr">
          <div>{results.value}</div>
          <div className="w-22 *:badge *:badge-lg *:rounded-md *:badge-soft">
            <Interpretation results={results} />
          </div>
        </div>
      </div>

      <div className="max-w-60 w-1/6">
        <div className={sub}>Reference Range</div>
        <div>{results.referenceRange ?? "-"}</div>
      </div>

      <div className="max-w-70 w-1/5">
        <div className={sub}>
          by <UserDisplay id={results.createdBy} />
        </div>
        <div>{format(results.createdAt)}</div>
      </div>

      <div className="w-30">
        <div className={sub}>Code</div>
        <div>{results.resultCode}</div>
      </div>
    </div>
  );
}
