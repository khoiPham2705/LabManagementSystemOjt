import { Icon } from "@components/icons/google";
import type { T_CatalogueDetails } from "@services/data/test-orders/type";

interface TestCatalogueCardProps {
  catalogue: T_CatalogueDetails;
  onClick?: (catalogueId: string) => void;
  onEdit?: (catalogueId: string) => void;
  onToggleStatus?: (catalogueId: string, active: boolean) => void;
}

export default function TestCatalogueCard({
  catalogue,
  onClick,
  onEdit,
  onToggleStatus,
}: TestCatalogueCardProps) {
  const handleToggleStatus = (e: React.MouseEvent) => {
    e.stopPropagation();
    onToggleStatus?.(catalogue.id, !catalogue.active);
  };

  const handleEdit = (e: React.MouseEvent) => {
    e.stopPropagation();
    onEdit?.(catalogue.id);
  };

  return (
    <div
      className="card bg-base-100 border border-base-300 hover:shadow-md transition-all duration-200 cursor-pointer"
      onClick={() => onClick?.(catalogue.id)}
    >
      <div className="card-body p-4">
        <div className="flex items-start justify-between gap-2 mb-2">
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-2 mb-1">
              <h3 className="font-semibold text-base truncate">{catalogue.fullName}</h3>
              {catalogue.abbreviation && (
                <span className="badge badge-sm badge-ghost">{catalogue.abbreviation}</span>
              )}
            </div>
            <p className="text-xs opacity-60">Code: {catalogue.testCode}</p>
          </div>
          <div className={`badge badge-sm ${catalogue.active ? "badge-success" : "badge-error"}`}>
            {catalogue.active ? "Active" : "Inactive"}
          </div>
        </div>

        {catalogue.description && (
          <p className="text-sm opacity-70 line-clamp-2 mb-2">{catalogue.description}</p>
        )}

        <div className="flex items-center gap-2 text-sm">
          <div className="flex items-center gap-1 opacity-70">
            <Icon name="straighten" />
            <span>Unit: {catalogue.unitOfMeasure || "N/A"}</span>
          </div>
        </div>

        {(onEdit || onToggleStatus) && (
          <div className="flex items-center gap-2 mt-2 pt-2 border-t border-base-300">
            {onEdit && (
              <button onClick={handleEdit} className="btn btn-xs btn-ghost gap-1">
                <Icon name="edit" />
                Edit
              </button>
            )}
            {onToggleStatus && (
              <button
                onClick={handleToggleStatus}
                className={`btn btn-xs gap-1 ${
                  catalogue.active ? "btn-error btn-outline" : "btn-success"
                }`}
              >
                <Icon name={catalogue.active ? "block" : "check_circle"} />
                {catalogue.active ? "Deactivate" : "Activate"}
              </button>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
